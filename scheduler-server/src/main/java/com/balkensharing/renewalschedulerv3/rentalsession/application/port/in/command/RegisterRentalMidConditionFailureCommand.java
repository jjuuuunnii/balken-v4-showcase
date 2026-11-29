package com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.command;

import com.balkensharing.renewalschedulerv3.common.validation.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
public class RegisterRentalMidConditionFailureCommand extends SelfValidating<RegisterRentalMidConditionFailureCommand> {

    @NotNull(message = "bikeId는 필수 값입니다.")
    private final String bikeId;

    @Builder
    public RegisterRentalMidConditionFailureCommand(String bikeId) {
        this.bikeId = bikeId;
        this.validateSelf();
    }

    public static RegisterRentalMidConditionFailureCommand of(String bikeId) {
        return RegisterRentalMidConditionFailureCommand.builder()
                .bikeId(bikeId)
                .build();
    }
}
