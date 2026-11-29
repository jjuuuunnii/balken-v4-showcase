package com.balkensharing.renewalbikev3.mqttrouter.application.factory;

import com.balkensharing.renewalbikev3.common.constant.MqttConstants;
import com.balkensharing.renewalbikev3.common.domain.event.BikeMessageEvent;
import com.balkensharing.renewalbikev3.common.domain.event.RentalEvent;
import com.balkensharing.renewalbikev3.common.domain.type.BikeEventType;
import com.balkensharing.renewalbikev3.common.domain.vo.Coordinate;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.function.Supplier;

@Component
public class RentalEventFactory implements BikeMessageEventFactory {

    @Override
    public BikeEventType supports() {
        return BikeEventType.RENTAL;
    }

    @Override
    public BikeMessageEvent create(
            JsonNode json,
            String bikeId,
            Supplier<Optional<Coordinate>> oldCoordinateSupplier,
            Supplier<Optional<Integer>> oldBatterySupplier
    ) {
        int status = json.path(MqttConstants.STATUS).asInt(0);

        Coordinate coordinate = extractCoordinate(json, oldCoordinateSupplier);

        return RentalEvent.of(
                bikeId,
                status == 0,
                coordinate
        );
    }
}
