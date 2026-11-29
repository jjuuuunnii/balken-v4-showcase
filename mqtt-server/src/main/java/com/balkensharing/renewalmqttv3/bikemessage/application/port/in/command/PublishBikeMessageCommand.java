package com.balkensharing.renewalmqttv3.bikemessage.application.port.in.command;

import com.balkensharing.renewalmqttv3.common.validation.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
public class PublishBikeMessageCommand extends SelfValidating<PublishBikeMessageCommand> {

    @NotNull(message = "Message는 필수입니다.")
    private final String message;

    @Builder
    public PublishBikeMessageCommand(String message) {
        this.message = message;
        this.validateSelf();
    }

    public static PublishBikeMessageCommand of(String message) {
        return PublishBikeMessageCommand.builder()
                .message(message)
                .build();
    }
}
