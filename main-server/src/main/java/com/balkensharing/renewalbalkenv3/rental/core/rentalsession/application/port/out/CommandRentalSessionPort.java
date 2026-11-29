package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out;

import com.balkensharing.renewalbalkenv3.common.annotation.bean.Port;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.aggregate.RentalSession;

@Port
public interface CommandRentalSessionPort {

    // ============== Create ===============
    void createRentalSession(RentalSession rentalSession);

    // ============= Update ===============
    void updateRentalSession(RentalSession rentalSession);

    // ============== Delete ===============
    void deleteRentalSession(RentalSession rentalSession);

    void deleteRentalSessionByBikeId(String bikeId);
}
