package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input;

import com.balkensharing.renewalbalkenv3.common.dto.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
public class LinkBikeToSessionInput extends SelfValidating<LinkBikeToSessionInput> {

    @NotNull(message = "bikeId는 필수값입니다.")
    private final String bikeId;

    @NotNull(message = "accountId는 필수값입니다.")
    private final Long accountId;

    @Builder
    public LinkBikeToSessionInput(
            String bikeId,
            Long accountId
    ) {
        this.bikeId = bikeId;
        this.accountId = accountId;

        this.validateSelf();
    }

    public static LinkBikeToSessionInput of(
            String bikeId,
            Long accountId
    ) {
        return LinkBikeToSessionInput.builder()
                .bikeId(bikeId)
                .accountId(accountId)
                .build();
    }
}
