package com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.command;

import com.balkensharing.renewalschedulerv3.common.validation.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
public class HandleRentalSucceededCommand extends SelfValidating<HandleRentalSucceededCommand> {

    @NotNull(message = "bikeId는 필수 값입니다.")
    private final String bikeId;

    @NotNull(message = "renterAccountId는 필수 값입니다.")
    private final Long renterAccountId;

    @NotNull(message = "rentedByUser는 필수 값입니다.")
    private final Boolean rentedByUser;

    @Builder
    public HandleRentalSucceededCommand(
            String bikeId,
            Long renterAccountId,
            Boolean rentedByUser
    ) {
        this.bikeId = bikeId;
        this.renterAccountId = renterAccountId;
        this.rentedByUser = rentedByUser;
        this.validateSelf();
    }

    public static HandleRentalSucceededCommand of(String bikeId, Long renterAccountId, Boolean rentedByUser) {
        return HandleRentalSucceededCommand.builder()
                .bikeId(bikeId)
                .renterAccountId(renterAccountId)
                .rentedByUser(rentedByUser)
                .build();
    }
}
