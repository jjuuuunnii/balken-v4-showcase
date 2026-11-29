package com.balkensharing.renewalsocketv3.websocket.application.port.in.command;

import com.balkensharing.renewalsocketv3.common.dto.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
public class HandleRentalSucceededCommand extends SelfValidating<HandleRentalSucceededCommand> {

    @NotNull(message = "bikeId는 필수 값입니다.")
    private final String bikeId;

    @NotNull(message = "accountId는 필수 값입니다.")
    private final Long accountId;

    @Builder
    public HandleRentalSucceededCommand(
            String bikeId,
            Long accountId
    ) {
        this.bikeId = bikeId;
        this.accountId = accountId;

        this.validateSelf();
    }

    public static HandleRentalSucceededCommand of(
            String bikeId,
            Long accountId
    ) {
        return HandleRentalSucceededCommand.builder()
                .bikeId(bikeId)
                .accountId(accountId)
                .build();
    }
}
