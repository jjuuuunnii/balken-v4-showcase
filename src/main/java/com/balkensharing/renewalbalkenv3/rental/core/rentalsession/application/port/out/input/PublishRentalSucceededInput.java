package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input;

import com.balkensharing.renewalbalkenv3.common.dto.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
public class PublishRentalSucceededInput extends SelfValidating<PublishRentalSucceededInput> {

    @NotNull(message = "bikeId는 필수입니다.")
    private final String bikeId;

    @NotNull(message = "accountId는 필수입니다.")
    private final Long accountId;

    @NotNull(message = "rentedByUser는 필수입니다.")
    private final Boolean rentedByUser;

    @Builder
    public PublishRentalSucceededInput(String bikeId, Long accountId, Boolean rentedByUser) {
        this.bikeId = bikeId;
        this.accountId = accountId;
        this.rentedByUser = rentedByUser;

        this.validateSelf();
    }

    public static PublishRentalSucceededInput of(String bikeId, Long accountId, Boolean rentedByUser) {
        return PublishRentalSucceededInput.builder()
                .bikeId(bikeId)
                .accountId(accountId)
                .rentedByUser(rentedByUser)
                .build();
    }
}
