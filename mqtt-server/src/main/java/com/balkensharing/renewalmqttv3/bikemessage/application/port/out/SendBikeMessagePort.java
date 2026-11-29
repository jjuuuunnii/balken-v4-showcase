package com.balkensharing.renewalmqttv3.bikemessage.application.port.out;

import com.balkensharing.renewalmqttv3.common.annotation.Port;

@Port
public interface SendBikeMessagePort {

    void sendBikeMessage(String message);
}
