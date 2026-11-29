package com.balkensharing.renewalschedulerv3.rentalsession.application.port.out;

import com.balkensharing.renewalschedulerv3.common.annotation.Port;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.PublishBikeRequestedLocationInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.PublishCalculateExpectedAmountInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.PublishRentalMidConditionFailureInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.PublishReturnMidConditionFailureInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.PublishTempLockMidConditionFailureInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.PublishTempUnlockMidConditionFailureInput;

@Port
public interface PublishKafkaMessagePort {

    void publishRentalMidConditionFailure(
            PublishRentalMidConditionFailureInput input
    );

    void publishBikeRequestedLocation(
            PublishBikeRequestedLocationInput input
    );

    void publishTempLockMidConditionFailure(
            PublishTempLockMidConditionFailureInput input
    );

    void publishTempUnlockMidConditionFailure(
            PublishTempUnlockMidConditionFailureInput input
    );

    void publishReturnMidConditionFailure(
            PublishReturnMidConditionFailureInput input
    );

    void publishCalculateExpectedAmount(
            PublishCalculateExpectedAmountInput input
    );
}
