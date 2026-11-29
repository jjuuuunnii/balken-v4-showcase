package com.balkensharing.renewalbikev3.mqttrouter.adapter.in.integrationevent;

import com.balkensharing.renewalbikev3.common.annotation.bean.IntegrationEventHandler;
import com.balkensharing.renewalbikev3.common.annotation.bean.IntegrationEventInboundAdapter;
import com.balkensharing.renewalbikev3.common.integration.integrationevent.EIntegrationEventType;
import com.balkensharing.renewalbikev3.common.integration.integrationevent.IntegrationEvent;
import com.balkensharing.renewalbikev3.mqttrouter.application.port.in.command.RouteEventCommand;
import com.balkensharing.renewalbikev3.mqttrouter.application.port.in.usecase.RouteEventUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@IntegrationEventInboundAdapter
public class MqttRouterIntegrationEventInboundAdapter {

    private final RouteEventUseCase routeEventUseCase;

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.RECEIEVED_MESSAGE_FROM_BIKE)
    public void handleBikeMessage(IntegrationEvent<?> event) {
        try {
            routeEventUseCase.execute(
                    RouteEventCommand.of(event.convertPayloadTo(String.class))
            );
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }
}
