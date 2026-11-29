package com.balkensharing.renewalbikev3.mqttrouter.application.factory;

import com.balkensharing.renewalbikev3.bikestatus.domain.policy.BatteryTolerancePolicy;
import com.balkensharing.renewalbikev3.common.constant.MqttConstants;
import com.balkensharing.renewalbikev3.common.domain.event.BikeMessageEvent;
import com.balkensharing.renewalbikev3.common.domain.type.BikeEventType;
import com.balkensharing.renewalbikev3.common.domain.vo.Coordinate;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.Optional;
import java.util.function.Supplier;

public interface BikeMessageEventFactory {

    BikeEventType supports();

    BikeMessageEvent create(
            JsonNode json,
            String bikeId,
            Supplier<Optional<Coordinate>> oldCoordinateSupplier,
            Supplier<Optional<Integer>> oldBatterySupplier
    );

    default Coordinate extractCoordinate(JsonNode json, Supplier<Optional<Coordinate>> oldSupplier) {
        String gps = json.path(MqttConstants.GPS).asText(null);
        return Coordinate.fromGpsOrElse(gps, oldSupplier);
    }

    default int extractBattery(JsonNode json, Supplier<Optional<Integer>> oldSupplier) {
        int newBattery = json.path(MqttConstants.BATTERY).asInt(0);
        return BatteryTolerancePolicy.applyBatteryTolerance(oldSupplier, newBattery);
    }
}
