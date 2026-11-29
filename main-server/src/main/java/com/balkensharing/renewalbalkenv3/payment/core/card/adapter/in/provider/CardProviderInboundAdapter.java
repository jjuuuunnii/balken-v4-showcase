package com.balkensharing.renewalbalkenv3.payment.core.card.adapter.in.provider;

import com.balkensharing.renewalbalkenv3.common.annotation.bean.ProviderInboundAdapter;
import com.balkensharing.renewalbalkenv3.common.exception.definition.ErrorCode;
import com.balkensharing.renewalbalkenv3.common.exception.type.CommonException;
import com.balkensharing.renewalbalkenv3.payment.api.CardProvider;
import com.balkensharing.renewalbalkenv3.payment.api.dto.CapitalCardDetailDto;
import com.balkensharing.renewalbalkenv3.payment.api.dto.CardDetailDto;
import com.balkensharing.renewalbalkenv3.payment.api.dto.PaymentDto;
import com.balkensharing.renewalbalkenv3.payment.core.card.application.port.in.command.PaymentRebalancingUnpaidUsageCommand;
import com.balkensharing.renewalbalkenv3.payment.core.card.application.port.in.command.PaymentRebalancingUsageCommand;
import com.balkensharing.renewalbalkenv3.payment.core.card.application.port.in.command.PaymentUnpaidCommand;
import com.balkensharing.renewalbalkenv3.payment.core.card.application.port.in.command.PaymentUsageCommand;
import com.balkensharing.renewalbalkenv3.payment.core.card.application.port.in.query.CheckCardRegisteredQuery;
import com.balkensharing.renewalbalkenv3.payment.core.card.application.port.in.query.ReadCapitalCardDetailQuery;
import com.balkensharing.renewalbalkenv3.payment.core.card.application.port.in.query.ReadCardDetailQuery;
import com.balkensharing.renewalbalkenv3.payment.core.card.application.port.in.result.PaymentResult;
import com.balkensharing.renewalbalkenv3.payment.core.card.application.port.in.result.ReadCapitalCardDetailResult;
import com.balkensharing.renewalbalkenv3.payment.core.card.application.port.in.result.ReadCardDetailResult;
import com.balkensharing.renewalbalkenv3.payment.core.card.application.port.in.usecase.CheckCardRegisteredUseCase;
import com.balkensharing.renewalbalkenv3.payment.core.card.application.port.in.usecase.PaymentUseCase;
import com.balkensharing.renewalbalkenv3.payment.core.card.application.port.in.usecase.ReadCapitalCardDetailUseCase;
import com.balkensharing.renewalbalkenv3.payment.core.card.application.port.in.usecase.ReadCardDetailUseCase;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

@ProviderInboundAdapter
@RequiredArgsConstructor
public class CardProviderInboundAdapter implements CardProvider {

    private final ReadCardDetailUseCase readCardDetailUseCase;
    private final ReadCapitalCardDetailUseCase readCapitalCardDetailUseCase;
    private final CheckCardRegisteredUseCase checkCardRegisteredUseCase;
    private final PaymentUseCase paymentUseCase;

    @Override
    public List<CardDetailDto> readCardDetails(Long userId) {
        List<ReadCardDetailResult> result = readCardDetailUseCase.execute(
                ReadCardDetailQuery.of(userId)
        );

        return result.stream()
                .map(card -> CardDetailDto.of(
                        card.getCardId(),
                        card.isKakaoPay(),
                        card.isCapitalCard(),
                        card.getCardPublisher(),
                        card.getCardNumber(),
                        card.getCardImgUrl(),
                        card.getCardNickname(),
                        card.getRegisteredAt()
                ))
                .toList();
    }

    @Override
    public Optional<CapitalCardDetailDto> readCapitalCardDetail(Long userId) {

        try {
            ReadCapitalCardDetailResult result = readCapitalCardDetailUseCase.execute(
                    ReadCapitalCardDetailQuery.of(userId)
            );

            return Optional.of(CapitalCardDetailDto.of(
                    result.getCardId(),
                    result.isCapitalCard(),
                    result.getCardPublisher(),
                    result.getCardNumber(),
                    result.getCardImgUrl(),
                    result.getCardNickname(),
                    result.getRegisteredAt()
            ));
        } catch (CommonException e) {
            if(e.getErrorCode() == ErrorCode.NOT_FOUND_CARD) return Optional.empty();
            throw e;
        }
    }

    @Override
    public boolean checkCardRegistered(Long userId) {

        return checkCardRegisteredUseCase.execute(
                CheckCardRegisteredQuery.of(userId)
        ).isRegistered();
    }

    @Override
    public PaymentDto paymentUnpaid(Long userId, Long usageHistoryId, String name, String phone, int amount) {

        PaymentResult result = paymentUseCase.execute(
                PaymentUnpaidCommand.of(
                        userId,
                        name,
                        phone,
                        usageHistoryId,
                        amount
                )
        );

        return PaymentDto.of(
                result.getAmount(),
                result.getApplyNum(),
                result.getCustomerUid(),
                result.getImpUid(),
                result.getMerchantUid(),
                result.getBillingName() == null ? null : result.getBillingName().name(),
                result.getPgTid(),
                result.isPaid(),
                result.getPaymentMethod(),
                result.getBillingId(),
                result.getFailReason(),
                result.getPaidAt(),
                result.getStartedAt(),
                result.getFailedAt(),
                result.isFree()
        );
    }

    @Override
    public PaymentDto paymentUsage(Long userId, String name, String phone, int finalAmount, int originalAmount, int pointDiscountAmount, int couponDiscountAmount) {

        PaymentResult result = paymentUseCase.execute(
                PaymentUsageCommand.of(
                        userId,
                        name,
                        phone,
                        finalAmount,
                        originalAmount,
                        pointDiscountAmount,
                        couponDiscountAmount
                )
        );

        return PaymentDto.of(
                result.getAmount(),
                result.getApplyNum(),
                result.getCustomerUid(),
                result.getImpUid(),
                result.getMerchantUid(),
                result.getBillingName() == null ? null : result.getBillingName().name(),
                result.getPgTid(),
                result.isPaid(),
                result.getPaymentMethod(),
                result.getBillingId(),
                result.getFailReason(),
                result.getPaidAt(),
                result.getStartedAt(),
                result.getFailedAt(),
                result.isFree()
        );
    }

    @Override
    public PaymentDto paymentRebalancingUsage(Long userId, String name, String phone, int amount) {

        PaymentResult result = paymentUseCase.execute(
                PaymentRebalancingUsageCommand.of(
                        userId,
                        name,
                        phone,
                        amount
                )
        );

        return PaymentDto.of(
                result.getAmount(),
                result.getApplyNum(),
                result.getCustomerUid(),
                result.getImpUid(),
                result.getMerchantUid(),
                result.getBillingName() == null ? null : result.getBillingName().name(),
                result.getPgTid(),
                result.isPaid(),
                result.getPaymentMethod(),
                result.getBillingId(),
                result.getFailReason(),
                result.getPaidAt(),
                result.getStartedAt(),
                result.getFailedAt(),
                result.isFree()
        );
    }

    @Override
    public PaymentDto paymentRebalancingUnpaidUsage(Long userId, Long rebalancingHistoryId, String name, String phone, int amount) {

        PaymentResult result = paymentUseCase.execute(
                PaymentRebalancingUnpaidUsageCommand.of(
                        userId,
                        name,
                        phone,
                        rebalancingHistoryId,
                        amount
                )
        );

        return PaymentDto.of(
                result.getAmount(),
                result.getApplyNum(),
                result.getCustomerUid(),
                result.getImpUid(),
                result.getMerchantUid(),
                result.getBillingName() == null ? null : result.getBillingName().name(),
                result.getPgTid(),
                result.isPaid(),
                result.getPaymentMethod(),
                result.getBillingId(),
                result.getFailReason(),
                result.getPaidAt(),
                result.getStartedAt(),
                result.getFailedAt(),
                result.isFree()
        );
    }
}
