package com.balkensharing.renewalbikev3.telemetry.application.port.out.input;

import com.balkensharing.renewalbikev3.common.domain.vo.Coordinate;
import com.balkensharing.renewalbikev3.common.dto.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
public class PublishRentalMidConditionSucceededMessageInput extends SelfValidating<PublishRentalMidConditionSucceededMessageInput> {

    @NotNull(message = "bikeId는 필수입니다.")
    private final String bikeId;

    @NotNull(message = "coordinate는 필수입니다.")
    private final Coordinate coordinate;

    @Builder
    private PublishRentalMidConditionSucceededMessageInput(
            String bikeId,
            Coordinate coordinate
    ) {
        this.bikeId = bikeId;
        this.coordinate = coordinate;
        this.validateSelf();
    }

    public static PublishRentalMidConditionSucceededMessageInput of(
            String bikeId,
            Coordinate coordinate
    ) {
        return PublishRentalMidConditionSucceededMessageInput.builder()
                .bikeId(bikeId)
                .coordinate(coordinate)
                .build();
    }
}
