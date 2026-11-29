package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out;

import com.balkensharing.renewalbalkenv3.common.annotation.bean.Port;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.LinkBikeToSessionInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishBikeZoneStatusUpdatedInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishCustomBeepSoundInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishExpectedAmountInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishFailedMessageInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishLightOnOffRequestInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishRentalRequestInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishRentalSucceededInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishReturnRequestInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishReturnSucceededInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishSecureLockRequestInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishTempLockRequestInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishTempLockSucceededInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishTempUnlockRequestInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishTempUnlockSucceededInput;

@Port
public interface RentalSessionKafkaPort {

    void publishFailedMessage(PublishFailedMessageInput failedMessageInput);

    void publishBikeRentalRequest(PublishRentalRequestInput input);

    void publishSecureLockRequest(PublishSecureLockRequestInput input);

    void publishBikeRentalSucceeded(PublishRentalSucceededInput input);

    void publishBikeTempLockRequest(PublishTempLockRequestInput input);

    void publishBikeTempLockSucceeded(PublishTempLockSucceededInput input);

    void publishBikeTempUnlockRequest(PublishTempUnlockRequestInput input);

    void publishBikeTempUnlockSucceeded(PublishTempUnlockSucceededInput input);

    void publishBikeReturnRequest(PublishReturnRequestInput input);

    void publishBikeReturnSucceeded(PublishReturnSucceededInput input);

    void publishBikeZoneStatusUpdated(PublishBikeZoneStatusUpdatedInput input);

    void publishBikeLightOnOffRequest(PublishLightOnOffRequestInput input);

    void publishExpectedAmount(PublishExpectedAmountInput input);

    void publishCustomBeepSound(PublishCustomBeepSoundInput input);

    void linkBikeToSession(LinkBikeToSessionInput input);
}
