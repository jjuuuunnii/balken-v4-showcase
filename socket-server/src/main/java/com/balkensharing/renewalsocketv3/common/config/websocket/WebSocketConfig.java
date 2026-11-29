package com.balkensharing.renewalsocketv3.common.config.websocket;

import com.balkensharing.renewalsocketv3.websocket.adapter.in.handler.CustomHandshakeHandler;
import com.balkensharing.renewalsocketv3.websocket.adapter.in.handler.WebSocketHandler;
import com.balkensharing.renewalsocketv3.websocket.adapter.in.interceptor.CustomHandshakeInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

    private final WebSocketHandler webSocketHandler;

    private final CustomHandshakeInterceptor customHandshakeInterceptor;

    private final CustomHandshakeHandler customHandshakeHandler; // 웹 전용

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 📌 앱(App) 클라이언트 → Authorization 헤더 사용
        registry.addHandler(webSocketHandler, "/ws/app")
                .addInterceptors(customHandshakeInterceptor)
                .setAllowedOrigins("*");

        // 📌 웹(Web) 클라이언트 → Sec-WebSocket-Protocol 사용
        registry.addHandler(webSocketHandler, "/ws/web")
                .setHandshakeHandler(customHandshakeHandler)
                .addInterceptors(customHandshakeInterceptor)
                .setAllowedOrigins("*");
    }
}

