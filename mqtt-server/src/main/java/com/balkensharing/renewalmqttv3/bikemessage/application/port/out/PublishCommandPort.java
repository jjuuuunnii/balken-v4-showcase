package com.balkensharing.renewalmqttv3.bikemessage.application.port.out;

import com.balkensharing.renewalmqttv3.common.annotation.Port;

@Port
public interface PublishCommandPort {

    void publishLockCommand(
            String bikeId
    );

    void publishUnlockCommand(
            String bikeId
    );

    void publishTempLockCommand(
            String bikeId
    );

    void publishTempUnlockCommand(
            String bikeId
    );

    void publishRequestedLocationCommand(
            String bikeId
    );

    void publishMotorLockCommand(
            String bikeId
    );

    void publishMotorUnlockCommand(
            String bikeId
    );

    void publishCustomBeepCommand(
            String bikeId
    );

    void publishBikeLightOnCommand(
            String bikeId
    );

    void publishBikeLightOffCommand(
            String bikeId
    );
}
