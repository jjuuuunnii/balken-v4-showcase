package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.in.provider;

import com.balkensharing.renewalbalkenv3.common.annotation.bean.ProviderInboundAdapter;
import com.balkensharing.renewalbalkenv3.common.exception.definition.ErrorCode;
import com.balkensharing.renewalbalkenv3.common.exception.type.CommonException;
import com.balkensharing.renewalbalkenv3.rental.api.RentalSessionProvider;
import com.balkensharing.renewalbalkenv3.rental.api.dto.ReadRentalSessionDetailDto;
import com.balkensharing.renewalbalkenv3.rental.api.dto.RentalSessionRentableBikeDto;
import com.balkensharing.renewalbalkenv3.rental.api.dto.ValidateReturnableZoneDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.query.CheckRentalSessionExistenceQueryByBikeId;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.query.CheckRentalSessionExistenceQueryByUserId;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.query.ReadRentalSessionDetailByBikeIdQuery;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.query.ReadRentalSessionDetailByUserIdQuery;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.query.ValidateRentalSessionRentableBikeQuery;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.query.ValidateReturnableZoneQuery;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.result.ReadRentalSessionBikeIdsResult;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.result.ReadRentalSessionDetailResult;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.result.ValidateReturnableZoneResult;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.CheckRentalSessionExistenceUseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.ReadRentalSessionBikeIdsUseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.ReadRentalSessionDetailUseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.ValidateRentalSessionRentableBikeUseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.ValidateReturnableZoneUseCase;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

@ProviderInboundAdapter
@RequiredArgsConstructor
public class RentalSessionProviderAdapter implements RentalSessionProvider {

    private final ReadRentalSessionDetailUseCase readRentalSessionDetailUseCase;
    private final CheckRentalSessionExistenceUseCase checkRentalSessionExistenceUseCase;
    private final ValidateReturnableZoneUseCase validateReturnableZoneUseCase;
    private final ValidateRentalSessionRentableBikeUseCase validateRentalSessionRentableBikeUseCase;
    private final ReadRentalSessionBikeIdsUseCase readRentalSessionBikeIdsUseCase;

    @Override
    public Optional<ReadRentalSessionDetailDto> readRentalSessionDetailByUserId(Long userId) {

        try {

            ReadRentalSessionDetailResult result =
                    readRentalSessionDetailUseCase.execute(ReadRentalSessionDetailByUserIdQuery.of(userId));

            return Optional.of(
                    ReadRentalSessionDetailDto.of(
                            result.getBikeId(),
                            result.getRenterAccountId(),
                            result.getRenterRole(),
                            result.getServiceAreaId(),
                            result.getRentalSessionStatus()
                    )
            );
        } catch (CommonException e) {
            if (e.getErrorCode() == ErrorCode.NOT_FOUND_RENTAL_SESSION) return Optional.empty();
            throw e;
        }
    }

    @Override
    public Optional<ReadRentalSessionDetailDto> readRentalSessionDetailByBikeId(String bikeId) {

        try {

            ReadRentalSessionDetailResult result =
                    readRentalSessionDetailUseCase.execute(ReadRentalSessionDetailByBikeIdQuery.of(bikeId));

            return Optional.of(
                    ReadRentalSessionDetailDto.of(
                            result.getBikeId(),
                            result.getRenterAccountId(),
                            result.getRenterRole(),
                            result.getServiceAreaId(),
                            result.getRentalSessionStatus()
                    )
            );
        } catch (CommonException e) {
            if (e.getErrorCode() == ErrorCode.NOT_FOUND_RENTAL_SESSION) return Optional.empty();
            throw e;
        }
    }

    @Override
    public List<String> readRentalSessionBikeIds() {

        ReadRentalSessionBikeIdsResult result = readRentalSessionBikeIdsUseCase.execute();

        return result.getBikeIds();
    }

    @Override
    public boolean checkRentalSessionExistsByUserId(Long userId) {

        return checkRentalSessionExistenceUseCase.execute(
                CheckRentalSessionExistenceQueryByUserId.of(userId)
        ).isExists();
    }

    @Override
    public boolean checkRentalSessionExistsByBikeId(String bikeId) {

        return checkRentalSessionExistenceUseCase.execute(
                CheckRentalSessionExistenceQueryByBikeId.of(bikeId)
        ).isExists();
    }

    @Override
    public Optional<ValidateReturnableZoneDto> validateReturnableZone(String bikeId, String latitude, String longitude) {

        try {

            ValidateReturnableZoneResult result = validateReturnableZoneUseCase.execute(
                    ValidateReturnableZoneQuery.of(bikeId, latitude, longitude)
            );

            return Optional.of(
                    ValidateReturnableZoneDto.of(result.getHubId())
            );
        } catch (CommonException e) {
            if (e.getErrorCode() == ErrorCode.NOT_LOCATED_IN_RETURNABLE_ZONE ||
                    e.getErrorCode() == ErrorCode.NOT_FOUND_RENTAL_SESSION
            ) return Optional.empty();

            throw e;
        }
    }

    @Override
    public List<RentalSessionRentableBikeDto> validateRentableBikes(List<String> bikeIds, Long serviceAreaId) {

        return validateRentalSessionRentableBikeUseCase.execute(
                ValidateRentalSessionRentableBikeQuery.of(
                        serviceAreaId,
                        bikeIds
                )
        ).getBikeRentableInfos().stream().map(
                bikeRentableInfo -> RentalSessionRentableBikeDto.of(
                        bikeRentableInfo.getBikeId(),
                        bikeRentableInfo.getServiceAreaId(),
                        bikeRentableInfo.isRentable()
                )
        ).toList();
    }
}
