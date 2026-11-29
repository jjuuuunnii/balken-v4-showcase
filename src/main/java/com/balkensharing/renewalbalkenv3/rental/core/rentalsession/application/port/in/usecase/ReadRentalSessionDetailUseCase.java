package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase;

import com.balkensharing.renewalbalkenv3.common.annotation.bean.ProviderUseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.query.ReadRentalSessionDetailByBikeIdQuery;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.query.ReadRentalSessionDetailByUserIdQuery;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.result.ReadRentalSessionDetailResult;

@ProviderUseCase
public interface ReadRentalSessionDetailUseCase {

    /**
     * 유저 ID로 대여 세션 상세 정보를 조회하는 UseCase
     *
     * @param query 유저 ID 조회 쿼리
     * @return 대여 세션 상세 정보
     */
    ReadRentalSessionDetailResult execute(
            ReadRentalSessionDetailByUserIdQuery query
    );

    /**
     * 자전거 ID로 대여 세션 상세 정보를 조회하는 UseCase
     *
     * @param query 자전거 ID 조회 쿼리
     * @return 대여 세션 상세 정보
     */
    ReadRentalSessionDetailResult execute(
            ReadRentalSessionDetailByBikeIdQuery query
    );
}
