package com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input;

import com.balkensharing.renewalschedulerv3.common.validation.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
public class PublishRentalMidConditionFailureInput extends SelfValidating<PublishRentalMidConditionFailureInput> {

    @NotNull(message = "bikeId는 필수값입니다.")
    private final String bikeId;

    @Builder
    public PublishRentalMidConditionFailureInput(
            String bikeId
    ) {
        this.bikeId = bikeId;
        this.validateSelf();
    }

    public static PublishRentalMidConditionFailureInput of(
            String bikeId
    ) {
        return PublishRentalMidConditionFailureInput.builder()
                .bikeId(bikeId)
                .build();
    }
}
