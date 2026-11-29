package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out;

import com.balkensharing.renewalbalkenv3.common.annotation.bean.Port;

@Port
public interface CheckRentalSessionPort {

    boolean existsByUserId(Long userId);

    boolean existsByBikeId(String bikeId);
}
