package com.balkensharing.renewalbalkenv3.rental.api;

import com.balkensharing.renewalbalkenv3.common.annotation.bean.Provider;
import com.balkensharing.renewalbalkenv3.rental.api.dto.ReadRentalSessionDetailDto;
import com.balkensharing.renewalbalkenv3.rental.api.dto.RentalSessionRentableBikeDto;
import com.balkensharing.renewalbalkenv3.rental.api.dto.ValidateReturnableZoneDto;

import java.util.List;
import java.util.Optional;

@Provider
public interface RentalSessionProvider {

    // ============== Read ==============
    Optional<ReadRentalSessionDetailDto> readRentalSessionDetailByUserId(Long userId);

    Optional<ReadRentalSessionDetailDto> readRentalSessionDetailByBikeId(String bikeId);

    List<String> readRentalSessionBikeIds();

    // ============== Check ==============
    boolean checkRentalSessionExistsByUserId(Long userId);

    boolean checkRentalSessionExistsByBikeId(String bikeId);

    // ============= Validate ============
    Optional<ValidateReturnableZoneDto> validateReturnableZone(String bikeId, String latitude, String longitude);

    List<RentalSessionRentableBikeDto> validateRentableBikes(List<String> bikeIds, Long serviceAreaId);
}
