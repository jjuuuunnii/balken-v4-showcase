package com.balkensharing.renewalbikev3.mqttrouter.application.service;

import com.balkensharing.renewalbikev3.common.utility.JsonParseUtil;
import com.balkensharing.renewalbikev3.mqttrouter.application.port.in.command.RouteEventCommand;
import com.balkensharing.renewalbikev3.mqttrouter.application.port.in.usecase.RouteEventUseCase;
import com.balkensharing.renewalbikev3.mqttrouter.application.router.EventRouter;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RouteEventService implements RouteEventUseCase {

    private final EventRouter router;

    @Override
    public void execute(RouteEventCommand command) {
        try {
            JsonNode json = JsonParseUtil.convertFromMessageToJsonNode(command.getMessage());
            router.execute(json, command.getMessage());
        } catch (Exception e) {
            log.error("[MQTT] Routing failed for message={}, cause={}, type={}",
                    abbreviate(command.getMessage()),
                    e.getMessage(),
                    e.getClass().getName(), e);
            throw e;
        }
    }

    /**
     * ============================= PRIVATE METHODS =============================
     */
    private String abbreviate(String s) {
        return (s == null || s.length() <= 200) ? s : s.substring(0, 200) + "...";
    }
}
