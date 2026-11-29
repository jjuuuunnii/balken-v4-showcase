package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input;

import com.balkensharing.renewalbalkenv3.common.dto.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
public class PublishRentalRequestInput extends SelfValidating<PublishRentalRequestInput> {

    @NotNull(message = "bikeId는 필수입니다.")
    private final String bikeId;

    @Builder
    public PublishRentalRequestInput(String bikeId) {
        this.bikeId = bikeId;
        this.validateSelf();
    }

    public static PublishRentalRequestInput of(String bikeId) {
        return PublishRentalRequestInput.builder()
                .bikeId(bikeId)
                .build();
    }
}
