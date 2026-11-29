package com.balkensharing.renewalbikev3.common.domain.event;

import com.balkensharing.renewalbikev3.common.domain.vo.Coordinate;
import com.balkensharing.renewalbikev3.common.dto.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
public class RentalEvent extends SelfValidating<RentalEvent> implements BikeMessageEvent {

    @NotNull(message = "bikeId는 필수값입니다.")
    private final String bikeId;

    @NotNull(message = "status는 필수값입니다.")
    private final Boolean status;

    @NotNull(message = "coordinate는 필수값입니다.")
    private final Coordinate coordinate;

    @Builder
    public RentalEvent(
            String bikeId,
            boolean status,
            Coordinate coordinate
    ) {
        this.bikeId = bikeId;
        this.status = status;
        this.coordinate = coordinate;
    }

    public static RentalEvent of(
            String bikeId,
            boolean status,
            Coordinate coordinate
    ) {
        return RentalEvent.builder()
                .bikeId(bikeId)
                .status(status)
                .coordinate(coordinate)
                .build();
    }
}
