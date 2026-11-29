package com.balkensharing.renewalsocketv3.websocket.application.port.out.input;

import com.balkensharing.renewalsocketv3.common.dto.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
public class SendFailedMessageInput extends SelfValidating<SendFailedMessageInput> {

    private final String redirectUrl;

    @NotNull(message = "bikeId는 필수 값입니다.")
    private final String bikeId;

    @NotNull(message = "title은 필수 값입니다.")
    private final String title;

    @NotNull(message = "content은 필수 값입니다.")
    private final String content;

    @Builder
    public SendFailedMessageInput(
            String redirectUrl,
            String bikeId,
            String title,
            String content
    ) {
        this.redirectUrl = redirectUrl;
        this.bikeId = bikeId;
        this.title = title;
        this.content = content;

        this.validateSelf();
    }

    public static SendFailedMessageInput of(
            String redirectUrl,
            String bikeId,
            String title,
            String content
    ) {
        return SendFailedMessageInput.builder()
                .redirectUrl(redirectUrl)
                .bikeId(bikeId)
                .title(title)
                .content(content)
                .build();
    }
}
