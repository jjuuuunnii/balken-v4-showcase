package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.event;

import com.balkensharing.renewalbalkenv3.common.annotation.bean.AsyncTransactionalEventListener;
import com.balkensharing.renewalbalkenv3.common.domain.interevent.CalculateExpectedAmountEvent;
import com.balkensharing.renewalbalkenv3.common.domain.interevent.StationReturnEvent;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command.ProcessStationReturnPreConditionCommand;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.query.CalculateExpectedAmountQuery;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.CalculateExpectedAmountUseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.ProcessStationReturnPreConditionUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RentalSessionEventHandler {

    private final ProcessStationReturnPreConditionUseCase processStationReturnPreConditionUseCase;
    private final CalculateExpectedAmountUseCase calculateExpectedAmountUseCase;

    @AsyncTransactionalEventListener
    public void onProcessStationReturnEvent(StationReturnEvent event) {

        processStationReturnPreConditionUseCase.execute(
                ProcessStationReturnPreConditionCommand.of(
                        event.getBikeId(),
                        event.getSlotId(),
                        event.getRenterAccountId(),
                        event.getRenterAccountRole()
                )
        );
    }

    @AsyncTransactionalEventListener
    public void onCalculateExpectedAmountEvent(CalculateExpectedAmountEvent event) {

        calculateExpectedAmountUseCase.execute(
                CalculateExpectedAmountQuery.of(event.getUserId())
        );
    }
}
