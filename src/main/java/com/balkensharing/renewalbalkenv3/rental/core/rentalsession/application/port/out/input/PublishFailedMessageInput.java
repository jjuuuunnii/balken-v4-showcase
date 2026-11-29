package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input;

import com.balkensharing.renewalbalkenv3.common.dto.SelfValidating;
import com.balkensharing.renewalbalkenv3.common.type.DeprecatedERentalSessionFailedType;
import com.balkensharing.renewalbalkenv3.common.type.ERentalSessionFailedType;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
public class PublishFailedMessageInput extends SelfValidating<PublishFailedMessageInput> {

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
    public PublishFailedMessageInput(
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

    public static PublishFailedMessageInput of(
            DeprecatedERentalSessionFailedType failedType,
            String bikeId,
            Long accountId
    ) {
        return PublishFailedMessageInput.builder()
                .redirectUrl(failedType.getRedirectUrl())
                .title(failedType.getTitle())
                .content(failedType.getContent())
                .shouldDeleteSession(failedType.isShouldDeleteSession())
                .bikeId(bikeId)
                .accountId(accountId)
                .build();
    }

    public static PublishFailedMessageInput of(
            ERentalSessionFailedType failedType,
            String bikeId,
            Long accountId
    ){
        return PublishFailedMessageInput.builder()
                .redirectUrl(failedType.getRedirectUrl())
                .title(failedType.getTitle())
                .content(failedType.getContent())
                .shouldDeleteSession(failedType.isShouldDeleteSession())
                .bikeId(bikeId)
                .accountId(accountId)
                .build();
    }
}
