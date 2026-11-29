package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.service;

import com.balkensharing.renewalbalkenv3.abnormalbike.api.AbnormalBikeProvider;
import com.balkensharing.renewalbalkenv3.common.domain.entity.Polygon;
import com.balkensharing.renewalbalkenv3.common.domain.interevent.RenewTaskEvent;
import com.balkensharing.renewalbalkenv3.common.domain.interevent.SendPushAlarmEvent;
import com.balkensharing.renewalbalkenv3.common.domain.vo.Coordinate;
import com.balkensharing.renewalbalkenv3.common.domain.vo.PolygonRegion;
import com.balkensharing.renewalbalkenv3.common.exception.type.ExternalServerException;
import com.balkensharing.renewalbalkenv3.common.port.SendReportPort;
import com.balkensharing.renewalbalkenv3.common.type.EEmergencyReportTemplate;
import com.balkensharing.renewalbalkenv3.common.type.EPushAlarmType;
import com.balkensharing.renewalbalkenv3.common.type.ERentalSessionFailedType;
import com.balkensharing.renewalbalkenv3.hub.api.ZoneProvider;
import com.balkensharing.renewalbalkenv3.hub.api.dto.ZoneDetailDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command.ProcessRentalMidConditionSucceededCommand;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.ProcessRentalMidConditionSucceededUseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.CommandRentalSessionPort;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.LoadRentalSessionPort;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.RentalSessionKafkaPort;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishFailedMessageInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishLightOnOffRequestInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishRentalSucceededInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.aggregate.RentalSession;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.DriveRestrictedArea;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.GeoConstraints;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.ReturnableZone;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.ZoneLocation;
import com.balkensharing.renewalbalkenv3.servicearea.api.DriveRestrictedAreaProvider;
import com.balkensharing.renewalbalkenv3.servicearea.api.ServiceAreaProvider;
import com.balkensharing.renewalbalkenv3.servicearea.api.dto.DriveRestrictedAreaDetailDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessRentalMidConditionSucceededService implements ProcessRentalMidConditionSucceededUseCase {

    private final ServiceAreaProvider serviceAreaProvider;
    private final ZoneProvider zoneProvider;
    private final DriveRestrictedAreaProvider driveRestrictedAreaProvider;
    private final AbnormalBikeProvider abnormalBikeProvider;

    private final LoadRentalSessionPort loadRentalSessionPort;
    private final CommandRentalSessionPort commandRentalSessionPort;
    private final RentalSessionKafkaPort rentalSessionKafkaPort;
    private final SendReportPort sendReportPort;

    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional(
            propagation = Propagation.REQUIRES_NEW,
            isolation = Isolation.READ_COMMITTED
    )
    public void execute(ProcessRentalMidConditionSucceededCommand command) {

        String bikeId = command.getBikeId();
        Coordinate coordinate = command.getCoordinate();

        RentalSession rentalSession = loadRentalSessionPort
                .loadRentalSessionByBikeId(bikeId)
                .orElse(null);

        if (rentalSession == null) return;

        Long accountId = rentalSession.getRentalInfo().rentalAccountId();
        Long serviceAreaId = rentalSession.getServiceAreaId();

        try {
            requestLightOnOff(bikeId, serviceAreaId);

            publishRentalSucceeded(bikeId, rentalSession.isRentedByUser(), accountId);

            rentalSession = updateCoordinate(rentalSession, coordinate);
            rentalSession = applyGeoConstraints(rentalSession, serviceAreaId);

            commandRentalSessionPort.updateRentalSession(rentalSession);

            postProcessBikeState(bikeId, rentalSession);

            sendPushAlarmIfUser(rentalSession, accountId);

            eventPublisher.publishEvent(
                    RenewTaskEvent.of(bikeId)
            );

        } catch (ExternalServerException e) {
            publishFailedAndCleanup(accountId, bikeId);
            sendEmergencyReport(e.getMessage());
        }
    }

    /**
     * ============================= PRIVATE METHODS =============================
     */
    private void requestLightOnOff(String bikeId, Long serviceAreaId) {

        boolean lightOnTime = serviceAreaProvider.isLightOnTime(serviceAreaId);
        rentalSessionKafkaPort.publishBikeLightOnOffRequest(
                PublishLightOnOffRequestInput.of(bikeId, lightOnTime)
        );
    }

    private RentalSession updateCoordinate(RentalSession rentalSession, Coordinate coordinate) {

        return rentalSession.updateRentalCoordinate(coordinate);
    }

    private void publishRentalSucceeded(String bikeId, boolean rentedByUser, Long accountId) {

        rentalSessionKafkaPort.publishBikeRentalSucceeded(
                PublishRentalSucceededInput.of(bikeId, accountId, rentedByUser)
        );
    }

    private RentalSession applyGeoConstraints(RentalSession rentalSession, Long serviceAreaId) {

        List<ZoneDetailDto> zoneDetails =
                zoneProvider.readReturnableZoneDetailsByServiceAreaId(serviceAreaId);

        List<DriveRestrictedAreaDetailDto> driveDetails =
                driveRestrictedAreaProvider.readDriveRestrictedAreaDetail(serviceAreaId);

        GeoConstraints geoConstraints = GeoConstraints.of(
                toReturnableZones(zoneDetails),
                DriveRestrictedArea.of(
                        PolygonRegion.of(
                                toDriveRestrictedPolygons(driveDetails)
                        )
                )
        );

        return rentalSession.updateGeoConstraints(geoConstraints);
    }

    private void postProcessBikeState(String bikeId, RentalSession rentalSession) {

        abnormalBikeProvider.removeLostBike(bikeId);

        if (isRentedFromZone(rentalSession)) {
            zoneProvider.unparkBikeFromZone(bikeId);
        }
    }

    private List<ReturnableZone> toReturnableZones(List<ZoneDetailDto> zoneDetails) {

        return zoneDetails.stream()
                .map(dto -> ReturnableZone.of(dto.hubId(), dto.polygonId(), dto.coordinates()))
                .toList();
    }

    private List<Polygon> toDriveRestrictedPolygons(List<DriveRestrictedAreaDetailDto> details) {

        return details.stream()
                .map(dto -> Polygon.of(dto.polygonId(), dto.coordinates()))
                .toList();
    }

    private boolean isRentedFromZone(RentalSession rentalSession) {

        return rentalSession.getRentalInfo().rentedLocation() instanceof ZoneLocation;
    }

    private void sendPushAlarmIfUser(RentalSession rentalSession, Long accountId) {

        if (!rentalSession.isRentedByUser()) return;

        eventPublisher.publishEvent(
                SendPushAlarmEvent.of(
                        accountId,
                        EPushAlarmType.BIKE_RENTAL_SUCCEEDED.getTitle(),
                        EPushAlarmType.BIKE_RENTAL_SUCCEEDED.getKoDescription(),
                        true
                )
        );
    }

    private void publishFailedAndCleanup(Long accountId, String bikeId) {

        rentalSessionKafkaPort.publishFailedMessage(
                PublishFailedMessageInput.of(
                        ERentalSessionFailedType.SYSTEM_ERROR_WITH_DISCONNECT,
                        bikeId,
                        accountId
                )
        );

        commandRentalSessionPort.deleteRentalSessionByBikeId(bikeId);
    }

    private void sendEmergencyReport(String message) {
        log.error(message);

        sendReportPort.sendEmergencyReport(
                EEmergencyReportTemplate.ETC_EMERGENCY_REPORT
                        .format(message, LocalDateTime.now())
        );
    }
}

