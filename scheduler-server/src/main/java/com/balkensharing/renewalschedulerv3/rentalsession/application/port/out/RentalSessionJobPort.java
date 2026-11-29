package com.balkensharing.renewalschedulerv3.rentalsession.application.port.out;

import com.balkensharing.renewalschedulerv3.common.annotation.Port;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.RegisterRentalMidConditionFailureInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.RegisterReturnMidConditionFailureInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.RegisterTempLockMidConditionFailureInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.RegisterTempUnlockMidConditionFailureInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.ScheduleBikeRequestedLocationInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.ScheduleCalculateExpectedAmountInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.UnregisterRentalMidConditionFailureInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.UnregisterReturnMidConditionFailureInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.UnregisterScheduleBikeRequestedLocationInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.UnregisterScheduleCalculateFareInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.UnregisterTempLockMidConditionFailureInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.UnregisterTempUnlockMidConditionFailureInput;

@Port
public interface RentalSessionJobPort {

    void registerRentalMidConditionFailure(
            RegisterRentalMidConditionFailureInput input
    );

    void registerTempLockMidConditionFailure(
            RegisterTempLockMidConditionFailureInput input
    );

    void registerTempUnlockMidConditionFailure(
            RegisterTempUnlockMidConditionFailureInput input
    );

    void registerReturnMidConditionFailure(
            RegisterReturnMidConditionFailureInput input
    );

    void unregisterRentalMidConditionFailure(
            UnregisterRentalMidConditionFailureInput input
    );

    void unregisterTempLockMidConditionFailure(
            UnregisterTempLockMidConditionFailureInput input
    );

    void unregisterTempUnlockMidConditionFailure(
            UnregisterTempUnlockMidConditionFailureInput input
    );

    void unregisterReturnMidConditionFailure(
            UnregisterReturnMidConditionFailureInput input
    );

    void scheduleBikeRequestedLocationJob(
            ScheduleBikeRequestedLocationInput input
    );

    void scheduleCalculateExpectedAmountJob(
            ScheduleCalculateExpectedAmountInput input
    );

    void unregisterBikeRequestedLocationJob(
            UnregisterScheduleBikeRequestedLocationInput input
    );

    void unregisterCalculateFareJob(
            UnregisterScheduleCalculateFareInput input
    );
}
