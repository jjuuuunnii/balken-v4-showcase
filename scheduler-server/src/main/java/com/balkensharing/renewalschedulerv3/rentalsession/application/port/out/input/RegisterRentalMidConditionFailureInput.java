package com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input;

import com.balkensharing.renewalschedulerv3.common.constants.JobTimeConstants;
import com.balkensharing.renewalschedulerv3.common.validation.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
public class RegisterRentalMidConditionFailureInput extends SelfValidating<RegisterRentalMidConditionFailureInput> {

    @NotNull(message = "bikeId는 필수입니다.")
    private final String bikeId;

    @NotNull(message = "delayInSeconds는 필수입니다.")
    private final Integer delayInSeconds = JobTimeConstants.UNRESPONSIVE_RENTAL_REQUEST_DELAY_SECONDS;

    @Builder
    private RegisterRentalMidConditionFailureInput(
            String bikeId
    ) {
        this.bikeId = bikeId;
        this.validateSelf();
    }

    public static RegisterRentalMidConditionFailureInput of(
            String bikeId
    ) {
        return RegisterRentalMidConditionFailureInput.builder()
                .bikeId(bikeId)
                .build();
    }
}
