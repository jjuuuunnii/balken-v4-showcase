package com.balkensharing.renewalsocketv3.websocket.adapter.in.integrationevent;

import com.balkensharing.renewalsocketv3.common.annotation.bean.IntegrationEventHandler;
import com.balkensharing.renewalsocketv3.common.annotation.bean.IntegrationEventInboundAdapter;
import com.balkensharing.renewalsocketv3.common.integration.integrationevent.EIntegrationEventType;
import com.balkensharing.renewalsocketv3.common.integration.integrationevent.IntegrationEvent;
import com.balkensharing.renewalsocketv3.websocket.adapter.in.integrationevent.dto.request.BikeZoneStatusUpdatedRequestDto;
import com.balkensharing.renewalsocketv3.websocket.adapter.in.integrationevent.dto.request.CleanInactiveWebsocketConnectionInMemoryRequestDto;
import com.balkensharing.renewalsocketv3.websocket.adapter.in.integrationevent.dto.request.LinkBikeToSessionRequestDto;
import com.balkensharing.renewalsocketv3.websocket.adapter.in.integrationevent.dto.request.RebalancingTimeoutRequestDto;
import com.balkensharing.renewalsocketv3.websocket.adapter.in.integrationevent.dto.request.RebalancingUpdatedExpectedAmountRequestDto;
import com.balkensharing.renewalsocketv3.websocket.adapter.in.integrationevent.dto.request.RemoveInactiveSessionRequestDto;
import com.balkensharing.renewalsocketv3.websocket.adapter.in.integrationevent.dto.request.TaskRentalSuccessMessageRequestDto;
import com.balkensharing.renewalsocketv3.websocket.adapter.in.integrationevent.dto.request.TaskTimeoutRequestDto;
import com.balkensharing.renewalsocketv3.websocket.adapter.in.integrationevent.dto.request.UpdatedExpectedAmountRequestDto;
import com.balkensharing.renewalsocketv3.websocket.adapter.in.integrationevent.dto.request.WebSocketFailedMessageRequestDto;
import com.balkensharing.renewalsocketv3.websocket.adapter.in.integrationevent.dto.request.WebSocketReturnSuccessMessageRequestDto;
import com.balkensharing.renewalsocketv3.websocket.adapter.in.integrationevent.dto.request.WebSocketSuccessMessageRequestDto;
import com.balkensharing.renewalsocketv3.websocket.adapter.in.integrationevent.dto.request.WebSocketTaskReturnSuccessMessageRequestDto;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.CloseInactiveWebsocketConnectionInMemoryCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.HandleBikeZoneStatusUpdatedCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.HandleRebalancingRentalSessionFlowFailedCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.HandleRebalancingRentalSucceededCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.HandleRebalancingReturnSucceededCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.HandleRebalancingTimeoutCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.HandleRebalancingUpdatedExpectedAmountCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.HandleRentalSessionFlowFailedCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.HandleRentalSucceededCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.HandleReturnSucceededCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.HandleTaskRentalSessionFlowFailedCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.HandleTaskRentalSucceededCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.HandleTaskReturnSucceededCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.HandleTaskTimeoutCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.HandleTempLockSucceededCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.HandleTempUnlockSucceededCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.HandleUpdatedExpectedAmountCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.LinkBikeToSessionCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.RemoveInactiveSessionCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.CloseInactiveWebsocketConnectionInMemoryUseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.ForceRemoveInactiveSessionsUseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.HandleBikeZoneStatusUpdatedUseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.HandleRebalancingRentalSessionFlowFailedUseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.HandleRebalancingRentalSucceededUseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.HandleRebalancingReturnSucceededUseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.HandleRebalancingTimeoutUseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.HandleRebalancingUpdatedExpectedAmountUseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.HandleRentalSessionFlowFailedUseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.HandleRentalSucceededUseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.HandleReturnSucceededUseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.HandleTaskRentalSessionFlowFailedUseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.HandleTaskRentalSucceededUseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.HandleTaskReturnSucceededUseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.HandleTaskTimeoutUseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.HandleTempLockSucceededUseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.HandleTempUnlockSucceededUseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.HandleUpdatedExpectedAmountUseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.LinkBikeToSessionUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@IntegrationEventInboundAdapter
public class WebSocketIntegrationInboundAdapter {

    private final HandleRentalSessionFlowFailedUseCase handleRentalSessionFlowFailedUseCase;
    private final HandleRentalSucceededUseCase handleRentalSucceededUseCase;
    private final HandleBikeZoneStatusUpdatedUseCase handleBikeZoneStatusUpdatedUseCase;
    private final HandleTempLockSucceededUseCase handleTempLockSucceededUseCase;
    private final HandleTempUnlockSucceededUseCase handleTempUnlockSucceededUseCase;
    private final HandleReturnSucceededUseCase handleReturnSucceededUseCase;
    private final HandleUpdatedExpectedAmountUseCase handleUpdatedExpectedAmountUseCase;
    private final CloseInactiveWebsocketConnectionInMemoryUseCase closeInactiveWebsocketConnectionInMemoryUseCase;
    private final LinkBikeToSessionUseCase linkBikeToSessionUseCase;
    private final ForceRemoveInactiveSessionsUseCase forceRemoveInactiveSessionsUseCase;
    private final HandleTaskRentalSessionFlowFailedUseCase handleTaskRentalSessionFlowFailedUseCase;
    private final HandleTaskRentalSucceededUseCase handleTaskRentalSucceededUseCase;
    private final HandleTaskReturnSucceededUseCase handleTaskReturnSucceededUseCase;
    private final HandleTaskTimeoutUseCase handleTaskTimeoutUseCase;
    private final HandleRebalancingRentalSucceededUseCase handleRebalancingRentalSucceededUseCase;
    private final HandleRebalancingReturnSucceededUseCase handleRebalancingReturnSucceededUseCase;
    private final HandleRebalancingRentalSessionFlowFailedUseCase handleRebalancingRentalSessionFlowFailedUseCase;
    private final HandleRebalancingTimeoutUseCase handleRebalancingTimeoutUseCase;
    private final HandleRebalancingUpdatedExpectedAmountUseCase handleRebalancingUpdatedExpectedAmountUseCase;

    private final String applicationInstanceId;

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.RENTAL_SESSION_FLOW_FAILED)
    public void onRentalFlowFailed(IntegrationEvent<?> event) {
        WebSocketFailedMessageRequestDto dto =
                event.convertPayloadTo(WebSocketFailedMessageRequestDto.class);

        handleRentalSessionFlowFailedUseCase.execute(
                HandleRentalSessionFlowFailedCommand.of(
                        dto.redirectUrl(),
                        dto.title(),
                        dto.content(),
                        dto.shouldDeleteSession(),
                        dto.bikeId(),
                        dto.accountId()
                )
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.RENTAL_SUCCEEDED)
    public void onRentalSucceeded(IntegrationEvent<?> event) {
        WebSocketSuccessMessageRequestDto dto =
                event.convertPayloadTo(WebSocketSuccessMessageRequestDto.class);

        handleRentalSucceededUseCase.execute(
                HandleRentalSucceededCommand.of(
                        dto.bikeId(),
                        dto.accountId()
                )
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.TEMP_LOCK_SUCCEEDED)
    public void onTempLockSucceeded(IntegrationEvent<?> event) {
        WebSocketSuccessMessageRequestDto dto =
                event.convertPayloadTo(WebSocketSuccessMessageRequestDto.class);

        handleTempLockSucceededUseCase.execute(
                HandleTempLockSucceededCommand.of(
                        dto.bikeId(),
                        dto.accountId()
                )
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.TEMP_UNLOCK_SUCCEEDED)
    public void onTempUnlockSucceeded(IntegrationEvent<?> event) {
        WebSocketSuccessMessageRequestDto dto =
                event.convertPayloadTo(WebSocketSuccessMessageRequestDto.class);

        handleTempUnlockSucceededUseCase.execute(
                HandleTempUnlockSucceededCommand.of(
                        dto.bikeId(),
                        dto.accountId()
                )
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.BIKE_ZONE_STATUS_UPDATED)
    public void onBikeZoneStatusUpdated(IntegrationEvent<?> event) {
        BikeZoneStatusUpdatedRequestDto dto =
                event.convertPayloadTo(BikeZoneStatusUpdatedRequestDto.class);

        handleBikeZoneStatusUpdatedUseCase.execute(
                HandleBikeZoneStatusUpdatedCommand.of(
                        dto.bikeId(),
                        dto.accountId(),
                        dto.locatedInZone(),
                        dto.hubId(),
                        dto.latitude(),
                        dto.longitude()
                )
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.RETURN_SUCCEEDED)
    public void onReturnSucceeded(IntegrationEvent<?> event) {
        WebSocketReturnSuccessMessageRequestDto dto =
                event.convertPayloadTo(WebSocketReturnSuccessMessageRequestDto.class);

        handleReturnSucceededUseCase.execute(
                HandleReturnSucceededCommand.of(
                        dto.bikeId(),
                        dto.renterAccountId(),
                        dto.returnerAccountId()
                )
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.EXPECTED_AMOUNT_UPDATED)
    public void onExpectedAmountUpdated(IntegrationEvent<?> event) {
        UpdatedExpectedAmountRequestDto dto =
                event.convertPayloadTo(UpdatedExpectedAmountRequestDto.class);

        handleUpdatedExpectedAmountUseCase.execute(
                HandleUpdatedExpectedAmountCommand.of(
                        dto.bikeId(),
                        dto.userId(),
                        dto.unlockFare(),
                        dto.perMinuteFare(),
                        dto.availableTime(),
                        dto.usageTime(),
                        dto.battery(),
                        dto.pointDiscountAmount(),
                        dto.couponDiscountAmount(),
                        dto.couponDiscountBenefit(),
                        dto.finalAmount()
                )
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.REBALANCING_EXPECTED_AMOUNT_UPDATED)
    public void onRebalancingExpectedAmountUpdated(IntegrationEvent<?> event) {
        RebalancingUpdatedExpectedAmountRequestDto dto =
                event.convertPayloadTo(RebalancingUpdatedExpectedAmountRequestDto.class);

        handleRebalancingUpdatedExpectedAmountUseCase.execute(
                HandleRebalancingUpdatedExpectedAmountCommand.of(
                        dto.bikeId(),
                        dto.userId(),
                        dto.unlockFare(),
                        dto.perMinuteFare(),
                        dto.availableTime(),
                        dto.usageTime(),
                        dto.battery(),
                        dto.finalAmount()
                )
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.CLOSE_INACTIVE_WEBSOCKET_IN_MEMORY_SESSIONS)
    public void onCloseInactiveInMemorySessions(IntegrationEvent<?> event) {
        CleanInactiveWebsocketConnectionInMemoryRequestDto dto =
                event.convertPayloadTo(CleanInactiveWebsocketConnectionInMemoryRequestDto.class);

        closeInactiveWebsocketConnectionInMemoryUseCase.execute(
                CloseInactiveWebsocketConnectionInMemoryCommand.of(
                        dto.accountId(),
                        dto.sourceInstanceId(),
                        applicationInstanceId
                )
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.LINK_BIKE_TO_SESSION)
    public void onLinkBikeToSession(IntegrationEvent<?> event) {
        LinkBikeToSessionRequestDto dto =
                event.convertPayloadTo(LinkBikeToSessionRequestDto.class);

        linkBikeToSessionUseCase.execute(
                LinkBikeToSessionCommand.of(
                        dto.bikeId(),
                        dto.accountId()
                )
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.FORCE_REMOVE_ACCOUNT_WEBSOCKET_SESSIONS)
    public void onForceRemoveAccountSessions(IntegrationEvent<?> event) {
        RemoveInactiveSessionRequestDto dto =
                event.convertPayloadTo(RemoveInactiveSessionRequestDto.class);

        forceRemoveInactiveSessionsUseCase.execute(
                RemoveInactiveSessionCommand.of(dto.bikeIds())
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.TASK_RENTAL_SESSION_FLOW_FAILED)
    public void onTaskRentalFlowFailed(IntegrationEvent<?> event) {
        WebSocketFailedMessageRequestDto dto =
                event.convertPayloadTo(WebSocketFailedMessageRequestDto.class);

        handleTaskRentalSessionFlowFailedUseCase.execute(
                HandleTaskRentalSessionFlowFailedCommand.of(
                        dto.redirectUrl(),
                        dto.title(),
                        dto.content(),
                        dto.shouldDeleteSession(),
                        dto.bikeId(),
                        dto.accountId()
                )
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.TASK_RENTAL_SUCCEEDED)
    public void onTaskRentalSucceeded(IntegrationEvent<?> event) {
        TaskRentalSuccessMessageRequestDto dto =
                event.convertPayloadTo(TaskRentalSuccessMessageRequestDto.class);

        handleTaskRentalSucceededUseCase.execute(
                HandleTaskRentalSucceededCommand.of(
                        dto.bikeId(),
                        dto.deadline(),
                        dto.accountId()
                )
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.TASK_RETURN_SUCCEEDED)
    public void onTaskReturnSucceeded(IntegrationEvent<?> event) {
        WebSocketTaskReturnSuccessMessageRequestDto dto =
                event.convertPayloadTo(WebSocketTaskReturnSuccessMessageRequestDto.class);

        handleTaskReturnSucceededUseCase.execute(
                HandleTaskReturnSucceededCommand.of(
                        dto.bikeId(),
                        dto.renterAccountId(),
                        dto.returnerAccountId(),
                        dto.completed(),
                        dto.earnedPoint(),
                        dto.hubName(),
                        dto.totalPoint()
                )
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.NOTICE_TASK_TIMEOUT)
    public void onTaskTimeout(IntegrationEvent<?> event) {
        TaskTimeoutRequestDto dto =
                event.convertPayloadTo(TaskTimeoutRequestDto.class);

        handleTaskTimeoutUseCase.execute(
                HandleTaskTimeoutCommand.of(
                        dto.bikeId(),
                        dto.accountId()
                )
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.REBALANCING_RENTAL_SUCCEEDED)
    public void onRebalancingRentalSucceeded(IntegrationEvent<?> event) {
        WebSocketSuccessMessageRequestDto dto =
                event.convertPayloadTo(WebSocketSuccessMessageRequestDto.class);

        handleRebalancingRentalSucceededUseCase.execute(
                HandleRebalancingRentalSucceededCommand.of(
                        dto.bikeId(),
                        dto.accountId()
                )
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.REBALANCING_RETURN_SUCCEEDED)
    public void onRebalancingReturnSucceeded(IntegrationEvent<?> event) {
        WebSocketReturnSuccessMessageRequestDto dto =
                event.convertPayloadTo(WebSocketReturnSuccessMessageRequestDto.class);

        handleRebalancingReturnSucceededUseCase.execute(
                HandleRebalancingReturnSucceededCommand.of(
                        dto.bikeId(),
                        dto.renterAccountId(),
                        dto.returnerAccountId()
                )
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.REBALANCING_RENTAL_SESSION_FLOW_FAILED)
    public void onRebalancingRentalFlowFailed(IntegrationEvent<?> event) {
        WebSocketFailedMessageRequestDto dto =
                event.convertPayloadTo(WebSocketFailedMessageRequestDto.class);

        handleRebalancingRentalSessionFlowFailedUseCase.execute(
                HandleRebalancingRentalSessionFlowFailedCommand.of(
                        dto.redirectUrl(),
                        dto.title(),
                        dto.content(),
                        dto.shouldDeleteSession(),
                        dto.bikeId(),
                        dto.accountId()
                )
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.NOTICE_REBALANCING_TIMEOUT)
    public void onRebalancingTimeout(IntegrationEvent<?> event) {
        RebalancingTimeoutRequestDto dto =
                event.convertPayloadTo(RebalancingTimeoutRequestDto.class);

        handleRebalancingTimeoutUseCase.execute(
                HandleRebalancingTimeoutCommand.of(
                        dto.bikeId(),
                        dto.userId()
                )
        );
    }

}
