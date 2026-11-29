package com.balkensharing.renewalschedulerv3.rentalsession.application.service;

import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.command.RegisterRentalMidConditionFailureCommand;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.usecase.RegisterRentalMidConditionFailureUseCase;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.RentalSessionJobPort;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.RegisterRentalMidConditionFailureInput;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RegisterRentalMidConditionFailureService implements RegisterRentalMidConditionFailureUseCase {

    private final RentalSessionJobPort rentalSessionJobPort;

    @Override
    public void execute(RegisterRentalMidConditionFailureCommand command) {
        rentalSessionJobPort.registerRentalMidConditionFailure(
                RegisterRentalMidConditionFailureInput.of(
                        command.getBikeId()
                )
        );
    }
}
