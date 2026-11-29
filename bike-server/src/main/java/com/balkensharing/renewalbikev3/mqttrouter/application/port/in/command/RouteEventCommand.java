package com.balkensharing.renewalbikev3.mqttrouter.application.port.in.command;

import com.balkensharing.renewalbikev3.common.dto.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
public class RouteEventCommand extends SelfValidating<RouteEventCommand> {

    @NotNull(message = "message는 필수값입니다.")
    private final String message;

    @Builder
    public RouteEventCommand(String message) {
        this.message = message;
        this.validateSelf();
    }

    public static RouteEventCommand of(String message) {
        return RouteEventCommand.builder()
                .message(message)
                .build();
    }
}
