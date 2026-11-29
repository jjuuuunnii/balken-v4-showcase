package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.service;

import com.balkensharing.renewalbalkenv3.common.domain.interevent.SendPushAlarmEvent;
import com.balkensharing.renewalbalkenv3.common.exception.type.ExternalServerException;
import com.balkensharing.renewalbalkenv3.common.port.SendReportPort;
import com.balkensharing.renewalbalkenv3.common.type.EEmergencyReportTemplate;
import com.balkensharing.renewalbalkenv3.common.type.EPushAlarmType;
import com.balkensharing.renewalbalkenv3.common.type.ERentalSessionFailedType;
import com.balkensharing.renewalbalkenv3.common.type.EReportTemplate;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command.ProcessRentalMidConditionFailureCommand;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.ProcessRentalMidConditionFailureUseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.CommandRentalSessionPort;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.LoadRentalSessionPort;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.RentalSessionKafkaPort;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishFailedMessageInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishSecureLockRequestInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.aggregate.RentalSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessRentalMidConditionFailureService implements ProcessRentalMidConditionFailureUseCase {

    private final LoadRentalSessionPort loadRentalSessionPort;
    private final CommandRentalSessionPort commandRentalSessionPort;
    private final RentalSessionKafkaPort rentalSessionKafkaPort;
    private final SendReportPort sendReportPort;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * 대여 중간조건 실패
     * <p>
     * 자전거의 응답 값 상태가 false == 자전거가 응답이 없는경우
     * 이 서비스는 유저, 슈퍼바이저에 의한 대여에 의해서만 발생
     */
    @Override
    public void execute(ProcessRentalMidConditionFailureCommand command) {

        String bikeId = command.getBikeId();

        RentalSession rentalSession = loadRentalSessionPort.loadRentalSessionByBikeId(bikeId)
                .orElse(null);

        if (rentalSession == null) return;

        try {
            Long userId = rentalSession.getRentalInfo().rentalAccountId();

            sendUserPushIfRequired(rentalSession, userId);

            rentalSessionKafkaPort.publishSecureLockRequest(
                    PublishSecureLockRequestInput.of(bikeId)
            );

            commandRentalSessionPort.deleteRentalSession(rentalSession);

            rentalSessionKafkaPort.publishFailedMessage(
                    PublishFailedMessageInput.of(
                            ERentalSessionFailedType.BIKE_TEMPORARY_RENTAL_UNAVAILABLE,
                            bikeId,
                            userId
                    )
            );

            sendReportPort.sendRentalMidConditionFailureReport(
                    EReportTemplate.RENTAL_MID_CONDITION_FAILURE_REPORT
                            .format(bikeId, LocalDateTime.now())
            );

        } catch (ExternalServerException e) {
            sendEmergencyReport(e.getMessage());
        }
    }

    /**
     * ============================= PRIVATE METHODS =============================
     */
    private void sendUserPushIfRequired(RentalSession rentalSession, Long userId) {
        if (!rentalSession.isRentedByUser()) return;

        eventPublisher.publishEvent(
                SendPushAlarmEvent.of(
                        userId,
                        EPushAlarmType.BIKE_RENTAL_FAILED.getTitle(),
                        EPushAlarmType.BIKE_RENTAL_FAILED.getKoDescription(),
                        true
                )
        );
    }

    private void sendEmergencyReport(String message) {
        log.error(message);

        sendReportPort.sendEmergencyReport(
                EEmergencyReportTemplate.ETC_EMERGENCY_REPORT
                        .format(message, LocalDateTime.now())
        );
    }
}

