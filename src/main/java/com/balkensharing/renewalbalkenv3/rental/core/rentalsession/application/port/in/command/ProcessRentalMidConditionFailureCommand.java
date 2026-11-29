package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command;

import com.balkensharing.renewalbalkenv3.common.dto.SelfValidating;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class ProcessRentalMidConditionFailureCommand extends SelfValidating<ProcessRentalMidConditionFailureCommand> {

    @NotBlank(message = "bikeId는 필수 값입니다.")
    private final String bikeId;

    private ProcessRentalMidConditionFailureCommand(String bikeId) {
        this.bikeId = bikeId;
        this.validateSelf();
    }

    public static ProcessRentalMidConditionFailureCommand of(String bikeId) {
        return new ProcessRentalMidConditionFailureCommand(bikeId.toUpperCase());
    }
}
