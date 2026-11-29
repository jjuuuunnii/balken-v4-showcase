package com.balkensharing.renewalbikev3.mqttrouter.application.port.in.usecase;

import com.balkensharing.renewalbikev3.common.annotation.bean.UseCase;
import com.balkensharing.renewalbikev3.mqttrouter.application.port.in.command.RouteEventCommand;

@UseCase
public interface RouteEventUseCase {

    /**
     * 바이크 메시지 이벤트를 퍼블리시하는 UseCase
     *
     * @param command 바이크 메시지 이벤트 퍼블리시를 위한 커맨드 객체
     */
    void execute(
            RouteEventCommand command
    );
}
