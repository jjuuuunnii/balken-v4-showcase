package com.balkensharing.renewalsocketv3.websocket.application.port.in.command;

import com.balkensharing.renewalsocketv3.common.dto.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
public class HandleRentalSessionFlowFailedCommand extends SelfValidating<HandleRentalSessionFlowFailedCommand> {

    private final String redirectUrl;

    @NotNull(message = "title은 필수 값입니다.")
    private final String title;

    @NotNull(message = "content은 필수 값입니다.")
    private final String content;

    @NotNull(message = "shouldDeleteSession은 필수 값입니다.")
    private final Boolean shouldDeleteSession;

    @NotNull(message = "bikeId는 필수 값입니다.")
    private final String bikeId;

    @NotNull(message = "accountId는 필수 값입니다.")
    private final Long accountId;

    @Builder
    public HandleRentalSessionFlowFailedCommand(
            String redirectUrl,
            String title,
            String content,
            Boolean shouldDeleteSession,
            String bikeId,
            Long accountId
    ) {
        this.redirectUrl = redirectUrl;
        this.title = title;
        this.content = content;
        this.shouldDeleteSession = shouldDeleteSession;
        this.bikeId = bikeId;
        this.accountId = accountId;

        this.validateSelf();
    }

    public static HandleRentalSessionFlowFailedCommand of(
            String redirectUrl,
            String title,
            String content,
            Boolean shouldDeleteSession,
            String bikeId,
            Long accountId
    ) {
        return HandleRentalSessionFlowFailedCommand.builder()
                .redirectUrl(redirectUrl)
                .title(title)
                .content(content)
                .shouldDeleteSession(shouldDeleteSession)
                .bikeId(bikeId)
                .accountId(accountId)
                .build();
    }
}
