package com.balkensharing.renewalbikev3.mqttrouter.application.router;

import com.balkensharing.renewalbikev3.common.domain.type.BikeEventType;
import com.balkensharing.renewalbikev3.mqttrouter.application.factory.BikeMessageEventFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class BikeMessageEventFactoryRegistry {

    private final Map<BikeEventType, BikeMessageEventFactory> map;

    public BikeMessageEventFactoryRegistry(List<BikeMessageEventFactory> factories) {
        this.map = factories.stream()
                .collect(Collectors.toMap(BikeMessageEventFactory::supports, f -> f));
    }

    public Optional<BikeMessageEventFactory> get(BikeEventType type) {
        return Optional.ofNullable(map.get(type));
    }
}
