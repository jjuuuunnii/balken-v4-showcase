package com.balkensharing.renewalschedulerv3.rentalsession.application.service;

import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.command.HandleRentalSucceededCommand;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.usecase.HandleRentalSucceededUseCase;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.RentalSessionJobPort;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.ScheduleBikeRequestedLocationInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.ScheduleCalculateExpectedAmountInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.UnregisterRentalMidConditionFailureInput;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HandleRentalSucceededService implements HandleRentalSucceededUseCase {

    private final RentalSessionJobPort rentalSessionJobPort;

    @Override
    public void execute(HandleRentalSucceededCommand command) {

        rentalSessionJobPort.unregisterRentalMidConditionFailure(
                UnregisterRentalMidConditionFailureInput.of(
                        command.getBikeId()
                )
        );

        if(command.getRentedByUser()){
            rentalSessionJobPort.scheduleBikeRequestedLocationJob(
                    ScheduleBikeRequestedLocationInput.of(
                            command.getBikeId()
                    )
            );

            rentalSessionJobPort.scheduleCalculateExpectedAmountJob(
                    ScheduleCalculateExpectedAmountInput.of(
                            command.getBikeId(),
                            command.getRenterAccountId()
                    )
            );
        }
    }
}
