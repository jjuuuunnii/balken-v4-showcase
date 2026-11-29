package com.balkensharing.renewalbikev3.telemetry.application.port.out;

import com.balkensharing.renewalbikev3.common.annotation.bean.Port;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishCrashDetectedMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishPeriodicBatteryMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishPeriodicLocationMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishRebalancingRentalMidConditionSucceededMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishRebalancingReturnMidConditionSucceededMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishRentalMidConditionSucceededMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishRequestedLocationMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishReturnMidConditionSucceededMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishTaskRentalMidConditionSucceededMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishTaskReturnMidConditionSucceededMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishTempLockMidConditionSucceededMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishTempUnlockMidConditionSucceededMessageInput;

@Port
public interface TelemetryKafkaPort {

    void publishRentalMidConditionSucceededMessage(
            PublishRentalMidConditionSucceededMessageInput input
    );

    void publishTaskRentalMidConditionSucceededMessage(
            PublishTaskRentalMidConditionSucceededMessageInput input
    );

    void publishRequestedLocationMessage(
            PublishRequestedLocationMessageInput input
    );

    void publishPeriodicLocationMessage(
            PublishPeriodicLocationMessageInput input
    );

    void publishTempLockMidConditionSucceededMessage(
            PublishTempLockMidConditionSucceededMessageInput input
    );

    void publishTempUnlockMidConditionSucceededMessage(
            PublishTempUnlockMidConditionSucceededMessageInput input
    );

    void publishPeriodicBatteryMessage(
            PublishPeriodicBatteryMessageInput input
    );

    void publishCrashDetectedMessage(
            PublishCrashDetectedMessageInput input
    );

    void publishReturnMidConditionSucceededMessage(
            PublishReturnMidConditionSucceededMessageInput input
    );

    void publishTaskReturnMidConditionSucceededMessage(
            PublishTaskReturnMidConditionSucceededMessageInput input
    );

    void publishRebalancingRentalMidConditionSucceededMessage(
            PublishRebalancingRentalMidConditionSucceededMessageInput input
    );

    void publishRebalancingReturnMidConditionSucceededMessage(
            PublishRebalancingReturnMidConditionSucceededMessageInput input
    );
}
