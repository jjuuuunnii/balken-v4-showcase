package com.balkensharing.renewalsocketv3.websocket.application.port.out.input;

import com.balkensharing.renewalsocketv3.common.dto.SelfValidating;
import com.balkensharing.renewalsocketv3.websocket.domain.type.EWebSocketPushMessageType;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
public class SendSucceededMessageInput extends SelfValidating<SendSucceededMessageInput> {

    @NotNull(message = "bikeId는 필수값입니다.")
    private final String bikeId;

    @NotNull(message = "type는 필수값입니다.")
    private final EWebSocketPushMessageType type;

    @Builder
    public SendSucceededMessageInput(
            String bikeId,
            EWebSocketPushMessageType type
    ) {
        this.bikeId = bikeId;
        this.type = type;
        this.validateSelf();
    }

    public static SendSucceededMessageInput of(
            String bikeId,
            EWebSocketPushMessageType type
    ) {
        return SendSucceededMessageInput.builder()
                .bikeId(bikeId)
                .type(type)
                .build();
    }
}
