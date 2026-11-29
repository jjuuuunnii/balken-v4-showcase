package com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input;

import com.balkensharing.renewalschedulerv3.common.validation.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
public class UnregisterRentalMidConditionFailureInput extends SelfValidating<UnregisterRentalMidConditionFailureInput> {

    @NotNull(message = "bikeId는 필수입니다.")
    private final String bikeId;

    @Builder
    private UnregisterRentalMidConditionFailureInput(
            String bikeId
    ) {
        this.bikeId = bikeId;
        this.validateSelf();
    }

    public static UnregisterRentalMidConditionFailureInput of(
            String bikeId
    ) {
        return UnregisterRentalMidConditionFailureInput.builder()
                .bikeId(bikeId)
                .build();
    }
}
