package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command;

import com.balkensharing.renewalbalkenv3.common.domain.vo.Coordinate;
import com.balkensharing.renewalbalkenv3.common.dto.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class ProcessRentalMidConditionSucceededCommand extends SelfValidating<ProcessRentalMidConditionSucceededCommand> {

    @NotNull(message = "bikeId는 필수값입니다.")
    private final String bikeId;

    @NotNull(message = "coordinate는 필수값입니다.")
    private final Coordinate coordinate;

    private ProcessRentalMidConditionSucceededCommand(
            String bikeId,
            Coordinate coordinate
    ) {
        this.bikeId = bikeId;
        this.coordinate = coordinate;
        this.validateSelf();
    }

    public static ProcessRentalMidConditionSucceededCommand of(
            String bikeId,
            Coordinate coordinate
    ) {
        return new ProcessRentalMidConditionSucceededCommand(
                bikeId.toUpperCase(),
                coordinate
        );
    }
}
