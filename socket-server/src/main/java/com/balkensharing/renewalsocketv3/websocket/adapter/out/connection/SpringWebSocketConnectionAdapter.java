package com.balkensharing.renewalsocketv3.websocket.adapter.out.connection;

import com.balkensharing.renewalsocketv3.common.dto.ResponseDto;
import com.balkensharing.renewalsocketv3.common.utility.JsonParseUtil;
import com.balkensharing.renewalsocketv3.websocket.adapter.out.connection.dto.SendSuccessMessageDto;
import com.balkensharing.renewalsocketv3.websocket.adapter.out.connection.dto.SendTaskRentalSuccessMessageDto;
import com.balkensharing.renewalsocketv3.websocket.adapter.out.connection.dto.SendTaskReturnSuccessMessageDto;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.WebSocketConnection;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.input.SendBikeLocationInput;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.input.SendBikeZoneStatusInput;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.input.SendExpectedAmountInput;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.input.SendFailedMessageInput;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.input.SendRebalancingExpectedAmountInput;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.input.SendSucceededMessageInput;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.input.SendTaskRentalSucceededMessageInput;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.input.SendTaskReturnSucceededMessageInput;
import com.balkensharing.renewalsocketv3.websocket.domain.type.EWebSocketPushMessageType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

@Slf4j
@RequiredArgsConstructor
public class SpringWebSocketConnectionAdapter implements
        WebSocketConnection
{

    private final WebSocketSession session;

    @Override
    public String getId() {
        return session.getId();
    }

    @Override
    public void sendFailedMessage(SendFailedMessageInput input) {
        try {
            if (this.isOpen()) {
                String responseMessage = JsonParseUtil.convertFromStringToJson(ResponseDto.error(input));
                log.info(responseMessage);
                session.sendMessage(
                        new TextMessage(responseMessage)
                );
            }
        } catch (Exception e) {
            throw new RuntimeException("메시지 전송 실패", e);
        }
    }

    @Override
    public void sendSuccessMessage(SendSucceededMessageInput input) {
        try {
            if (this.isOpen()) {
                String responseMessage = JsonParseUtil.convertFromStringToJson(
                        ResponseDto.ok(
                                input.getType(),
                                SendSuccessMessageDto.of(input.getBikeId())
                        )
                );
                log.info(responseMessage);
                session.sendMessage(
                        new TextMessage(responseMessage)
                );
            }
        } catch (Exception e) {
            throw new RuntimeException("메시지 전송 실패", e);
        }
    }

    @Override
    public void sendTaskRentalSuccessMessage(SendTaskRentalSucceededMessageInput input) {
        try {
            if (this.isOpen()) {
                String responseMessage = JsonParseUtil.convertFromStringToJson(
                        ResponseDto.ok(
                                input.getType(),
                                SendTaskRentalSuccessMessageDto.of(
                                        input.getBikeId(),
                                        input.getDeadline()
                                )
                        )
                );
                log.info(responseMessage);
                session.sendMessage(
                        new TextMessage(responseMessage)
                );
            }
        } catch (Exception e) {
            throw new RuntimeException("메시지 전송 실패", e);
        }
    }

    @Override
    public void sendTaskReturnSuccessMessage(SendTaskReturnSucceededMessageInput input) {
        try {
            if (this.isOpen()) {
                String responseMessage = JsonParseUtil.convertFromStringToJson(
                        ResponseDto.ok(
                                input.getType(),
                                SendTaskReturnSuccessMessageDto.of(
                                        input.getBikeId(),
                                        input.isCompleted(),
                                        input.getEarnedPoint(),
                                        input.getHubName(),
                                        input.getTotalPoint()
                                )
                        )
                );
                log.info(responseMessage);
                session.sendMessage(
                        new TextMessage(responseMessage)
                );
            }
        } catch (Exception e) {
            throw new RuntimeException("메시지 전송 실패", e);
        }
    }

    @Override
    public void sendConnectedMessage() {
        try {
            if (this.isOpen()) {
                String responseMessage = JsonParseUtil.convertFromStringToJson(
                        ResponseDto.ok(
                                EWebSocketPushMessageType.CONNECT_SESSION_SUCCEEDED
                        )
                );
                log.info(responseMessage);
                session.sendMessage(
                        new TextMessage(responseMessage)
                );
            }
        } catch (Exception e) {
            throw new RuntimeException("메시지 전송 실패", e);
        }
    }

    @Override
    public void sendBikeZoneStatusMessage(SendBikeZoneStatusInput input) {
        try {
            if (this.isOpen()) {
                String responseMessage = JsonParseUtil.convertFromStringToJson(
                        ResponseDto.ok(
                                EWebSocketPushMessageType.BIKE_ZONE_STATUS_UPDATED,
                                input
                        )
                );
                log.info(responseMessage);
                session.sendMessage(
                        new TextMessage(responseMessage)
                );
            }
        } catch (Exception e) {
            throw new RuntimeException("자전거 구역 상태 메시지 전송 실패", e);
        }

    }

    @Override
    public void sendExpectedAmountMessage(SendExpectedAmountInput input) {
        try {
            if (this.isOpen()) {
                String responseMessage = JsonParseUtil.convertFromStringToJson(
                        ResponseDto.ok(
                                EWebSocketPushMessageType.EXPECTED_AMOUNT_INFO,
                                input
                        )
                );
                log.info(responseMessage);
                session.sendMessage(
                        new TextMessage(responseMessage)
                );
            }
        } catch (Exception e) {
            throw new RuntimeException("예상 금액 메시지 전송 실패", e);
        }
    }

    @Override
    public void sendRebalancingExpectedAmountMessage(SendRebalancingExpectedAmountInput input) {
        try {
            if (this.isOpen()) {
                String responseMessage = JsonParseUtil.convertFromStringToJson(
                        ResponseDto.ok(
                                EWebSocketPushMessageType.REBALANCING_EXPECTED_AMOUNT_INFO,
                                input
                        )
                );
                log.info(responseMessage);
                session.sendMessage(
                        new TextMessage(responseMessage)
                );
            }
        } catch (Exception e) {
            throw new RuntimeException("예상 금액 메시지 전송 실패", e);
        }
    }

    @Override
    public void sendBikeLocationMessage(SendBikeLocationInput input) {
        try {
            if (this.isOpen()) {
                String responseMessage = JsonParseUtil.convertFromStringToJson(
                        ResponseDto.ok(
                                EWebSocketPushMessageType.BIKE_LOCATION_UPDATED,
                                input
                        )
                );
                log.info(responseMessage);
                session.sendMessage(
                        new TextMessage(responseMessage)
                );
            }
        } catch (Exception e) {
            throw new RuntimeException("자전거 위치 메시지 전송 실패", e);
        }
    }

    @Override
    public boolean isOpen() {
        return session.isOpen();
    }

    @Override
    public void close() {
        try {
            session.close();
        } catch (Exception e) {
            throw new RuntimeException("세션 종료 실패", e);
        }
    }

    @Override
    public void sendServerShutdownMessage() {
        try {
            if (this.isOpen()) {
                String responseMessage = JsonParseUtil.convertFromStringToJson(
                        ResponseDto.ok(
                                EWebSocketPushMessageType.SERVER_DOWN
                        )
                );
                log.info(responseMessage);
                session.sendMessage(
                        new TextMessage(responseMessage)
                );
            }
        } catch (Exception e) {
            throw new RuntimeException("서버 종료 메시지 전송 실패", e);
        }
    }
}
