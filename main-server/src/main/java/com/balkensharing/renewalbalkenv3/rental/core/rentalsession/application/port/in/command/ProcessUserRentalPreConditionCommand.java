package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command;

import com.balkensharing.renewalbalkenv3.common.dto.SelfValidating;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class ProcessUserRentalPreConditionCommand extends SelfValidating<ProcessUserRentalPreConditionCommand> {

    @NotNull(message = "userId는 필수값입니다.")
    private final Long userId;

    @NotBlank(message = "bikeId는 필수값입니다.")
    private final String bikeId;

    private ProcessUserRentalPreConditionCommand(
            Long userId,
            String bikeId
    ) {
        this.userId = userId;
        this.bikeId = bikeId;

        this.validateSelf();
    }

    public static ProcessUserRentalPreConditionCommand of(
            Long userId,
            String bikeId
    ) {
        return new ProcessUserRentalPreConditionCommand(
                userId, bikeId.toUpperCase()
        );
    }
}
