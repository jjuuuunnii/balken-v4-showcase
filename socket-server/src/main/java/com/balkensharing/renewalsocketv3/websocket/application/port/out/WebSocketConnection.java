package com.balkensharing.renewalsocketv3.websocket.application.port.out;

import com.balkensharing.renewalsocketv3.common.annotation.bean.Port;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.input.SendBikeLocationInput;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.input.SendBikeZoneStatusInput;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.input.SendExpectedAmountInput;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.input.SendFailedMessageInput;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.input.SendRebalancingExpectedAmountInput;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.input.SendSucceededMessageInput;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.input.SendTaskRentalSucceededMessageInput;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.input.SendTaskReturnSucceededMessageInput;

@Port
public interface WebSocketConnection {
    String getId();

    void sendFailedMessage(SendFailedMessageInput input);

    void sendSuccessMessage(SendSucceededMessageInput input);

    void sendTaskRentalSuccessMessage(SendTaskRentalSucceededMessageInput input);

    void sendTaskReturnSuccessMessage(SendTaskReturnSucceededMessageInput input);

    void sendConnectedMessage();

    void sendBikeZoneStatusMessage(SendBikeZoneStatusInput input);

    void sendExpectedAmountMessage(SendExpectedAmountInput input);

    void sendRebalancingExpectedAmountMessage(SendRebalancingExpectedAmountInput input);

    void sendBikeLocationMessage(SendBikeLocationInput input);

    boolean isOpen();

    void close();

    void sendServerShutdownMessage();
}
