package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.in.web.command;

import com.balkensharing.renewalbalkenv3.common.annotation.bean.AccountID;
import com.balkensharing.renewalbalkenv3.common.dto.ResponseDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.in.web.dto.request.RequestUserRentalRequestDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.in.web.dto.request.RequestUserTempLockRequestDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.in.web.dto.request.RequestUserTempUnlockRequestDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.in.web.dto.request.RequestUserZoneReturnRequestDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command.ProcessUserRentalPreConditionCommand;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command.ProcessUserTempLockPreConditionCommand;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command.ProcessUserTempUnlockPreConditionCommand;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command.ProcessUserZoneReturnPreConditionCommand;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.query.CalculateExpectedAmountQuery;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.CalculateExpectedAmountUseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.ProcessUserRentalPreConditionUseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.ProcessUserTempLockPreConditionUseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.ProcessUserTempUnlockPreConditionUseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.ProcessUserZoneReturnPreConditionUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v4/users/rental-sessions")
public class RentalSessionUserCommandV4Controller {

    private final ProcessUserRentalPreConditionUseCase processUserRentalPreConditionUseCase;
    private final ProcessUserTempLockPreConditionUseCase processUserTempLockPreConditionUseCase;
    private final ProcessUserTempUnlockPreConditionUseCase processUserTempUnlockPreConditionUseCase;
    private final ProcessUserZoneReturnPreConditionUseCase processUserZoneReturnPreConditionUseCase;
    private final CalculateExpectedAmountUseCase calculateExpectedAmountUseCase;

    /**
     * (유저) 자전거 대여 하기
     */
    @PostMapping("/rental-request")
    public ResponseDto<Void> requestUserRental(
            @AccountID Long userId,
            @RequestBody RequestUserRentalRequestDto requestDto
    ) {
        processUserRentalPreConditionUseCase.execute(
                ProcessUserRentalPreConditionCommand.of(
                        userId,
                        requestDto.bikeId()
                )
        );

        return ResponseDto.ok(null);
    }

    /**
     * (유저) 자전거 일시잠금 하기
     */
    @PostMapping("/temp-lock-request")
    public ResponseDto<Void> requestUserTempLock(
            @AccountID Long userId,
            @RequestBody RequestUserTempLockRequestDto requestDto
    ) {
        processUserTempLockPreConditionUseCase.execute(
                ProcessUserTempLockPreConditionCommand.of(
                        userId,
                        requestDto.bikeId()
                )
        );

        return ResponseDto.ok(null);
    }

    /**
     * (유저) 자전거 일시잠금 해제 하기
     */
    @PostMapping("/temp-unlock-request")
    public ResponseDto<Void> requestUserTempUnlock(
            @AccountID Long userId,
            @RequestBody RequestUserTempUnlockRequestDto requestDto
    ) {
        processUserTempUnlockPreConditionUseCase.execute(
                ProcessUserTempUnlockPreConditionCommand.of(
                        userId,
                        requestDto.bikeId()
                )
        );

        return ResponseDto.ok(null);
    }

    /**
     * (유저) 존 반납 하기
     */
    @PostMapping("/zone-return-request")
    public ResponseDto<Void> requestUserZoneReturn(
            @AccountID Long userId,
            @RequestBody RequestUserZoneReturnRequestDto requestDto
    ) {
        processUserZoneReturnPreConditionUseCase.execute(
                ProcessUserZoneReturnPreConditionCommand.of(
                        userId,
                        requestDto.bikeId(),
                        requestDto.hubId()
                )
        );

        return ResponseDto.ok(null);
    }

    /**
     * (유저) 대여중 예상 결제 정보 받기
     */
    @GetMapping("/trigger-expected-amounts")
    public ResponseDto<Void> triggerCalculateExpectedAmounts(
            @AccountID Long userId
    ) {
        calculateExpectedAmountUseCase.execute(
                CalculateExpectedAmountQuery.of(userId)
        );

        return ResponseDto.ok(null);
    }
}
