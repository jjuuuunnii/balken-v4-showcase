package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.service;

import com.balkensharing.renewalbalkenv3.batteryleveltier.api.BatteryLevelTierProvider;
import com.balkensharing.renewalbalkenv3.batteryleveltier.api.dto.ValidateRentableTierDto;
import com.balkensharing.renewalbalkenv3.bike.api.BikeProvider;
import com.balkensharing.renewalbalkenv3.bike.api.dto.BikeDetailDto;
import com.balkensharing.renewalbalkenv3.certification.api.ServiceAreaCertificationProvider;
import com.balkensharing.renewalbalkenv3.common.exception.definition.ErrorCode;
import com.balkensharing.renewalbalkenv3.common.exception.type.CommonException;
import com.balkensharing.renewalbalkenv3.common.exception.type.ExternalServerException;
import com.balkensharing.renewalbalkenv3.common.port.SendReportPort;
import com.balkensharing.renewalbalkenv3.common.type.EEmergencyReportTemplate;
import com.balkensharing.renewalbalkenv3.common.type.ERentalSessionFailedType;
import com.balkensharing.renewalbalkenv3.hub.api.HubProvider;
import com.balkensharing.renewalbalkenv3.hub.api.PricingPolicyHubProvider;
import com.balkensharing.renewalbalkenv3.hub.api.dto.ParkingLocationDto;
import com.balkensharing.renewalbalkenv3.hub.api.dto.PricingPolicyDetailDto;
import com.balkensharing.renewalbalkenv3.identity.api.UserProvider;
import com.balkensharing.renewalbalkenv3.identity.api.dto.UserDetailDto;
import com.balkensharing.renewalbalkenv3.payment.api.CardProvider;
import com.balkensharing.renewalbalkenv3.rebalancing.api.RebalancingHistoryProvider;
import com.balkensharing.renewalbalkenv3.rebalancing.api.RebalancingRentalSessionProvider;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command.ProcessUserRentalPreConditionCommand;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.ProcessUserRentalPreConditionUseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.CheckRentalSessionPort;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.CommandRentalSessionPort;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.RentalSessionKafkaPort;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.LinkBikeToSessionInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishFailedMessageInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishRentalRequestInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.aggregate.RentalSession;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.ParkingLocation;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.RentalFareSnapshot;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.SlotLocation;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.ZoneLocation;
import com.balkensharing.renewalbalkenv3.rental.core.usagehistory.application.port.out.CheckUsageHistoryPort;
import com.balkensharing.renewalbalkenv3.task.api.TaskProvider;
import com.balkensharing.renewalbalkenv3.task.api.TaskRentalSessionProvider;
import com.balkensharing.renewalbalkenv3.task.api.dto.TaskRentableBikeDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessUserRentalPreConditionService implements ProcessUserRentalPreConditionUseCase {

    private final BikeProvider bikeProvider;
    private final ServiceAreaCertificationProvider serviceAreaCertificationProvider;
    private final CardProvider cardProvider;
    private final TaskRentalSessionProvider taskRentalSessionProvider;
    private final RebalancingRentalSessionProvider rebalancingRentalSessionProvider;
    private final BatteryLevelTierProvider batteryLevelTierProvider;
    private final TaskProvider taskProvider;
    private final HubProvider hubProvider;
    private final PricingPolicyHubProvider pricingPolicyHubProvider;
    private final UserProvider userProvider;
    private final RebalancingHistoryProvider rebalancingHistoryProvider;

    private final CheckUsageHistoryPort checkUsageHistoryPort;
    private final CheckRentalSessionPort checkRentalSessionPort;
    private final CommandRentalSessionPort commandRentalSessionPort;
    private final RentalSessionKafkaPort rentalSessionKafkaPort;
    private final SendReportPort sendReportPort;

    /**
     * 대여 전 검증 로직 순서
     * <p>
     * 1. 자전거 존재 여부 확인
     * 2. 미납 사용 여부 확인
     * 3. 사용자 카드 등록 여부 확인
     * 4. 이미 대여 중인 자전거인지 확인 (RentalSession, TaskRentalSession, RebalancingRentalSession)
     * 5. 사용자 서비스 지역 인증 여부 확인
     * 6. 자전거 대여 가능 여부 확인
     * 7. 슬롯, 혹은 존에 존재하는 자전거인지 확인
     */
    @Override
    public void execute(ProcessUserRentalPreConditionCommand command) {

        final String bikeId = command.getBikeId();
        final Long userId = command.getUserId();

        try {
            rentalSessionKafkaPort.linkBikeToSession(LinkBikeToSessionInput.of(bikeId, userId));

            BikeDetailDto bikeDetail = bikeProvider.readBikeByBikeId(bikeId)
                    .orElseThrow(() -> new CommonException(ErrorCode.NOT_FOUND_BIKE));

            if(!bikeDetail.enabled()){
                throw new CommonException(ErrorCode.CAN_NOT_RENTAL_BIKE);
            }

            Long serviceAreaId = bikeDetail.serviceAreaId();

            validateUserConditions(userId, serviceAreaId);

            validateRentalSessionConditions(bikeId, userId);

            validateBatteryTierCondition(bikeDetail.batteryLevel(), serviceAreaId);

            validateTaskCondition(bikeId, serviceAreaId);

            ParkingLocation parkingLocation = resolveParkingLocation(bikeId);

            PricingPolicyDetailDto pricing = pricingPolicyHubProvider.readNowPricingPolicyDetail(parkingLocation.getHubId())
                    .orElseThrow(() -> new CommonException(ErrorCode.NOT_FOUND_PRICING_POLICY));

            UserDetailDto userDetail = userProvider.readUserDetail(userId)
                    .orElseThrow(() -> new CommonException(ErrorCode.NOT_FOUND_USER));

            RentalSession rentalSession = RentalSession.pendingUserRental(
                    bikeId,
                    serviceAreaId,
                    userId,
                    userDetail.name(),
                    userDetail.phone(),
                    parkingLocation,
                    RentalFareSnapshot.rentedByUser(
                            pricing.unlockFare(),
                            pricing.perMinuteFare()
                    ),
                    bikeDetail.batteryLevel()
            );
            commandRentalSessionPort.createRentalSession(rentalSession);

            rentalSessionKafkaPort.publishBikeRentalRequest(PublishRentalRequestInput.of(bikeId));

        } catch (CommonException e) {
            ERentalSessionFailedType failedType = ERentalSessionFailedType.fromErrorCode(e.getErrorCode());
            publishFailedAndCleanup(failedType, userId, bikeId);

        } catch (IllegalArgumentException | ExternalServerException e) {
            publishFailedAndCleanup(ERentalSessionFailedType.SYSTEM_ERROR_WITH_DISCONNECT, userId, bikeId);
            sendEmergencyReport(e.getMessage());
        }
    }

    /**
     * ============================= PRIVATE METHODS =============================
     */
    private void validateUserConditions(Long userId, Long serviceAreaId) {

        if (!serviceAreaCertificationProvider.checkServiceAreaCertification(userId, serviceAreaId)) {
            throw new CommonException(ErrorCode.NOT_CERTIFIED_SERVICE_AREA);
        }

        if (!cardProvider.checkCardRegistered(userId)) {
            throw new CommonException(ErrorCode.NOT_FOUND_REGISTER_CARD);
        }

        if (checkUsageHistoryPort.checkUnpaidUsageHistory(userId)) {
            throw new CommonException(ErrorCode.HAVE_UNPAID_USAGE);
        }

        if(rebalancingHistoryProvider.checkUnpaidRebalancingHistory(userId)){
            throw new CommonException(ErrorCode.HAVE_UNPAID_USAGE);
        }
    }

    private void validateRentalSessionConditions(String bikeId, Long userId) {

        if (checkRentalSessionPort.existsByUserId(userId)) {
            throw new CommonException(ErrorCode.ALREADY_RENTAL_BIKE);
        }

        if (checkRentalSessionPort.existsByBikeId(bikeId)) {
            throw new CommonException(ErrorCode.ALREADY_RENTAL_BIKE_BY_OTHER_USER);
        }

        if (taskRentalSessionProvider.checkTaskRentalSessionExistsByBikeId(bikeId)) {
            throw new CommonException(ErrorCode.ALREADY_RENTAL_BIKE_BY_OTHER_USER);
        }

        if (rebalancingRentalSessionProvider.checkRebalancingRentalSessionExistsByBikeId(bikeId)) {
            throw new CommonException(ErrorCode.ALREADY_RENTAL_BIKE_BY_OTHER_USER);
        }
    }

    private void validateBatteryTierCondition(int batteryLevel, Long serviceAreaId) {

        ValidateRentableTierDto validateRentableTierDto = batteryLevelTierProvider.validateRentableTier(batteryLevel, serviceAreaId);
        if (!validateRentableTierDto.rentableTier()) {
            throw new CommonException(ErrorCode.CAN_NOT_RENTAL_BIKE_CAUSE_LOW_BATTERY);
        }
    }

    private void validateTaskCondition(String bikeId, Long serviceAreaId) {

        TaskRentableBikeDto taskRentableBike = taskProvider.validateRentableBike(bikeId, serviceAreaId);
        if (!taskRentableBike.rentable()) {
            throw new CommonException(ErrorCode.CAN_NOT_RENTAL_BIKE_CAUSE_TASK_EXISTS);
        }
    }

    private ParkingLocation resolveParkingLocation(String bikeId) {

        ParkingLocationDto dto = hubProvider.readBikeParkingLocationByBikeId(bikeId)
                .orElseThrow(() -> new CommonException(ErrorCode.CAN_NOT_RENTAL_BIKE_CAUSE_NOT_PARKED));

        return dto.locatedInStation()
                ? SlotLocation.create(dto.hubId(), dto.slotId(), dto.logicalStationId())
                : ZoneLocation.create(dto.hubId());
    }

    private void publishFailedAndCleanup(ERentalSessionFailedType failedType, Long userId, String bikeId) {

        rentalSessionKafkaPort.publishFailedMessage(
                PublishFailedMessageInput.of(
                        failedType,
                        bikeId,
                        userId
                )
        );

        if(failedType.isShouldDeleteSession()){
            commandRentalSessionPort.deleteRentalSessionByBikeId(bikeId);
        }
    }

    private void sendEmergencyReport(String message) {
        log.error(message);

        sendReportPort.sendEmergencyReport(
                EEmergencyReportTemplate.ETC_EMERGENCY_REPORT
                        .format(message, LocalDateTime.now())
        );
    }
}
