package com.balkensharing.renewalmqttv3.bikemessage.application.port.in.command;

import com.balkensharing.renewalmqttv3.common.validation.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
public class PublishUnlockCommand extends SelfValidating<PublishUnlockCommand> {

    @NotNull(message = "bikeId는 필수 값입니다.")
    private final String bikeId;

    @Builder
    public PublishUnlockCommand(String bikeId) {
        this.bikeId = bikeId;
        this.validateSelf();
    }

    public static PublishUnlockCommand of(String bikeId) {
        return PublishUnlockCommand.builder()
                .bikeId(bikeId)
                .build();
    }
}
