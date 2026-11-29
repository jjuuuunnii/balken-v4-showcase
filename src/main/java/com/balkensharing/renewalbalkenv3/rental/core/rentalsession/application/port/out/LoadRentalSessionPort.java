package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out;

import com.balkensharing.renewalbalkenv3.common.annotation.bean.Port;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.aggregate.RentalSession;

import java.util.List;
import java.util.Optional;

@Port
public interface LoadRentalSessionPort {

    Optional<RentalSession> loadRentalSessionByUserId(Long userId);

    List<RentalSession> loadAllRentalSessionsBySupervisorId(Long supervisorId);

    Optional<RentalSession> loadRentalSessionByBikeId(String bikeId);

    List<RentalSession> loadRentalSessionsByBikeIds(List<String> bikeIds);

    List<String> loadAllRentalSessionBikeIds();
}
