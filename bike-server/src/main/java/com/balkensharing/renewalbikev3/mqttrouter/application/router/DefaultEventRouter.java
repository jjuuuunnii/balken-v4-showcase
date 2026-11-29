package com.balkensharing.renewalbikev3.mqttrouter.application.router;

import com.balkensharing.renewalbikev3.bikestatus.application.port.in.query.ReadBikeStatusMetadataQuery;
import com.balkensharing.renewalbikev3.bikestatus.application.port.in.result.ReadBikeStatusMetadataResult;
import com.balkensharing.renewalbikev3.bikestatus.application.port.in.usecase.ReadBikeStatusMetadataUseCase;
import com.balkensharing.renewalbikev3.common.constant.MqttConstants;
import com.balkensharing.renewalbikev3.common.domain.event.BikeMessageEvent;
import com.balkensharing.renewalbikev3.common.domain.type.BikeEventType;
import com.balkensharing.renewalbikev3.common.domain.type.EMqttCommandType;
import com.balkensharing.renewalbikev3.common.domain.vo.Coordinate;
import com.balkensharing.renewalbikev3.mqttrouter.application.factory.BikeMessageEventFactory;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

@Slf4j
@Component
@RequiredArgsConstructor
public class DefaultEventRouter implements EventRouter {

    private final BikeMessageEventFactoryRegistry factoryRegistry;
    private final ReadBikeStatusMetadataUseCase readBikeStatusMetadataUseCase;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * ============================= PRIVATE METHODS =============================
     */
    private static <T> Supplier<T> memoize(Supplier<T> supplier) {
        final AtomicReference<T> cache = new AtomicReference<>();
        return () -> {
            T val = cache.get();
            if (val == null) {
                val = supplier.get();
                cache.compareAndSet(null, val);
            }
            return cache.get();
        };
    }

    @Override
    public void execute(JsonNode json, String raw) {
        String bikeId = json.path(MqttConstants.BIKE_ID).asText(null);
        if (bikeId == null || bikeId.isBlank()) {
            log.warn("[MQTT] bikeId is missing: message = {}", abbreviate(raw));
            return;
        }

        int cmd = json.path(MqttConstants.COMMAND).asInt();
        EMqttCommandType mqttType = EMqttCommandType.from(cmd).orElse(null);
        if (mqttType == null) {
            return;
        }
        BikeEventType eventType = mqttType.getEventType();

        BikeMessageEventFactory factory = factoryRegistry.get(eventType).orElse(null);
        if (factory == null) {
            log.warn("[MQTT] No matching event factory found: type = {}, message = {}", eventType, abbreviate(raw));
            return;
        }

        Supplier<Optional<Coordinate>> oldCoordinateSupplier = memoize(() -> {
            ReadBikeStatusMetadataResult result =
                    readBikeStatusMetadataUseCase.execute(ReadBikeStatusMetadataQuery.of(bikeId));
            return Optional.ofNullable(result).map(ReadBikeStatusMetadataResult::getCoordinate);
        });

        Supplier<Optional<Integer>> oldBatterySupplier = memoize(() -> {
            ReadBikeStatusMetadataResult result =
                    readBikeStatusMetadataUseCase.execute(ReadBikeStatusMetadataQuery.of(bikeId));
            return Optional.ofNullable(result).map(ReadBikeStatusMetadataResult::getBatteryLevel);
        });

        BikeMessageEvent event = factory.create(json, bikeId, oldCoordinateSupplier, oldBatterySupplier);
        eventPublisher.publishEvent(event);
    }

    private String abbreviate(String s) {
        if (s == null) return null;
        return (s.length() <= 200) ? s : s.substring(0, 200) + "...";
    }
}
