package com.balkensharing.renewalbikev3.mqttrouter.application.router;

import com.fasterxml.jackson.databind.JsonNode;

public interface EventRouter {

    void execute(
            JsonNode json,
            String rawMessage
    );
}
