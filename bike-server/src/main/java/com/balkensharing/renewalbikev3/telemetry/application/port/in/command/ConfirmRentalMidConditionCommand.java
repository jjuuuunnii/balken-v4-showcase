package com.balkensharing.renewalbikev3.telemetry.application.port.in.command;

import com.balkensharing.renewalbikev3.common.domain.vo.Coordinate;
import com.balkensharing.renewalbikev3.common.dto.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
public class ConfirmRentalMidConditionCommand extends SelfValidating<ConfirmRentalMidConditionCommand> {

    @NotNull(message = "bikeId는 필수값입니다.")
    private final String bikeId;

    @NotNull(message = "status는 필수값입니다.")
    private final Boolean status;

    @NotNull(message = "coordinate는 필수값입니다.")
    private final Coordinate coordinate;

    @Builder
    public ConfirmRentalMidConditionCommand(
            String bikeId,
            Boolean status,
            Coordinate coordinate
    ) {
        this.bikeId = bikeId;
        this.status = status;
        this.coordinate = coordinate;
    }

    public static ConfirmRentalMidConditionCommand of(
            String bikeId,
            Boolean status,
            Coordinate coordinate
    ) {
        return ConfirmRentalMidConditionCommand.builder()
                .bikeId(bikeId)
                .status(status)
                .coordinate(coordinate)
                .build();
    }
}
