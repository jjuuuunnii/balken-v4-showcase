package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.persistence;

import com.balkensharing.renewalbalkenv3.common.adapter.out.persistence.PolygonMapper;
import com.balkensharing.renewalbalkenv3.common.adapter.out.persistence.PolygonRegionMapper;
import com.balkensharing.renewalbalkenv3.common.domain.vo.Coordinate;
import com.balkensharing.renewalbalkenv3.common.type.EParkingLocationType;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.persistence.redis.DriveRestrictedAreaRedisEntity;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.persistence.redis.LocationSnapshotRedisEntity;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.persistence.redis.ParkingLocationRedisEntity;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.persistence.redis.RentalSessionRedisEntity;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.persistence.redis.ReturnableZoneRedisEntity;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.persistence.redis.TempLockSnapShotRedisEntity;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.aggregate.RentalSession;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.DriveRestrictedArea;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.GeoConstraints;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.LocationSnapshot;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.LostLocation;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.ParkingLocation;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.RentalFareSnapshot;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.RentalInfo;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.ReturnInfo;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.ReturnableZone;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.SlotLocation;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.TempLockSnapshot;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.ZoneLocation;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
public class RentalSessionMapper {

    private final PolygonRegionMapper polygonRegionMapper;
    private final PolygonMapper polygonMapper;

    public RentalSession toDomain(RentalSessionRedisEntity entity) {
        if (entity == null) return null;

        RentalInfo rentalInfo = RentalInfo.builder()
                .rentalAccountId(entity.getRentalAccountId())
                .rentalAccountName(entity.getRentalAccountName())
                .rentalAccountPhone(entity.getRentalAccountPhone())
                .rentalAccountRole(entity.getRentalAccountRole())
                .rentedLocation(toParkingLocationDomain(entity.getRentedLocation()))
                .rentedBatteryLevel(entity.getRentedBatteryLevel())
                .rentedAt(entity.getRentedAt())
                .build();

        ReturnInfo returnInfo = null;
        if (entity.getReturnAccountId() != null
                || entity.getReturnAccountRole() != null
                || entity.getReturnedLocation() != null
                || entity.getReturnedBatteryLevel() != null
                || entity.getReturnedAt() != null) {
            returnInfo = ReturnInfo.builder()
                    .returnAccountId(entity.getReturnAccountId())
                    .returnAccountRole(entity.getReturnAccountRole())
                    .returnedLocation(toParkingLocationDomain(entity.getReturnedLocation()))
                    .returnedBatteryLevel(entity.getReturnedBatteryLevel())
                    .returnedAt(entity.getReturnedAt())
                    .build();
        }

        RentalFareSnapshot rentalFareSnapshot = RentalFareSnapshot.rentedByUser(
                entity.getUnlockAmount(),
                entity.getPerMinuteAmount()
        );

        List<ReturnableZone> returnableZones = toReturnableZoneDomains(entity.getReturnableZone());

        DriveRestrictedArea driveRestrictedArea = (entity.getDriveRestrictedArea() != null)
                ? toDriveRestrictedAreaDomain(entity.getDriveRestrictedArea())
                : DriveRestrictedArea.empty();

        GeoConstraints geoConstraints = GeoConstraints.of(returnableZones, driveRestrictedArea);

        return RentalSession.builder()
                .bikeId(entity.getBikeId())
                .serviceAreaId(entity.getServiceAreaId())
                // rental
                .rentalInfo(rentalInfo)

                // return (nullable)
                .returnInfo(returnInfo)

                // fare
                .rentalFareSnapshot(rentalFareSnapshot)

                // status
                .rentalSessionStatus(entity.getRentalSessionStatus())

                // snapshots
                .tempLockSnapshots(toTempLockSnapshotDomains(entity.getTempLockSnapshots()))
                .locationSnapshots(toLocationSnapshots(entity.getLocationSnapshots()))

                // geo constraints
                .geoConstraints(geoConstraints)
                .build();
    }

    public RentalSessionRedisEntity toEntity(RentalSession domain) {
        if (domain == null) return null;

        RentalInfo ri = domain.getRentalInfo();
        ReturnInfo rti = domain.getReturnInfo();
        GeoConstraints gc = domain.getGeoConstraints();

        return RentalSessionRedisEntity.builder()
                .bikeId(domain.getBikeId())
                .serviceAreaId(domain.getServiceAreaId())
                // rental
                .rentalAccountId(ri.rentalAccountId())
                .rentalAccountName(ri.rentalAccountName())
                .rentalAccountPhone(ri.rentalAccountPhone())
                .rentalAccountRole(ri.rentalAccountRole())
                .rentedLocation(toParkingLocationRedisEntity(ri.rentedLocation()))
                .rentedBatteryLevel(ri.rentedBatteryLevel())
                .rentedAt(ri.rentedAt())
                // return (nullable)
                .returnAccountId(rti != null ? rti.returnAccountId() : null)
                .returnAccountRole(rti != null ? rti.returnAccountRole() : null)
                .returnedLocation(toParkingLocationRedisEntity(rti != null ? rti.returnedLocation() : null))
                .returnedBatteryLevel(rti != null ? rti.returnedBatteryLevel() : null)
                .returnedAt(rti != null ? rti.returnedAt() : null)

                // fare
                .unlockAmount(domain.getRentalFareSnapshot().unlockAmount())
                .perMinuteAmount(domain.getRentalFareSnapshot().perMinuteAmount())

                // status
                .rentalSessionStatus(domain.getRentalSessionStatus())

                // snapshots
                .tempLockSnapshots(toTempLockRedisEntityEntities(domain.getTempLockSnapshots()))
                .locationSnapshots(toLocationSnapshotRedisEntities(domain.getLocationSnapshots()))

                // geo constraints
                .driveRestrictedArea(toDriveRestrictedAreaRedisEntity(gc.driveRestrictedArea()))
                .returnableZones(toReturnableZoneRedisEntity(gc.returnableZones()))
                .build();
    }

    /* ============================= PRIVATE ============================= */
    private ParkingLocation toParkingLocationDomain(ParkingLocationRedisEntity entity) {
        if (entity == null || entity.getParkingLocationType() == null) return null;

        Coordinate coordinate = (entity.getLatitude() != null && entity.getLongitude() != null)
                ? Coordinate.of(entity.getLatitude(), entity.getLongitude())
                : null;

        return switch (entity.getParkingLocationType()) {
            case SLOT -> SlotLocation.builder()
                    .hubId(entity.getHubId())
                    .slotId(entity.getSlotId())
                    .logicalStationId(entity.getLogicalStationId())
                    .coordinate(coordinate)
                    .build();
            case ZONE -> ZoneLocation.builder()
                    .hubId(entity.getHubId())
                    .coordinate(coordinate)
                    .build();
            case LOST -> LostLocation.builder()
                    .coordinate(coordinate)
                    .build();
        };
    }

    private ParkingLocationRedisEntity toParkingLocationRedisEntity(ParkingLocation location) {
        if (location == null) return null;

        Coordinate c = location.getCoordinate();

        EParkingLocationType type = location.isLostLocation()
                ? EParkingLocationType.LOST
                : (location.isSlot() ? EParkingLocationType.SLOT : EParkingLocationType.ZONE);

        return ParkingLocationRedisEntity.builder()
                .parkingLocationType(type)
                .hubId(location.getHubId())
                .slotId(location.isSlot() ? location.getSlotId() : null)
                .logicalStationId(location.isSlot() ? location.getLogicalStationId() : null)
                .latitude(c != null ? c.latitude() : null)
                .longitude(c != null ? c.longitude() : null)
                .build();
    }

    private List<TempLockSnapshot> toTempLockSnapshotDomains(List<TempLockSnapShotRedisEntity> entities) {
        if (entities == null || entities.isEmpty()) return Collections.emptyList();

        return entities.stream()
                .map(e -> TempLockSnapshot.builder()
                        .tempLockedAt(e.getTempLockedAt())
                        .tempLockedLocation(
                                (e.getTempLockedLatitude() != null && e.getTempLockedLongitude() != null)
                                        ? Coordinate.of(e.getTempLockedLatitude(), e.getTempLockedLongitude())
                                        : null
                        )
                        .tempUnlockedAt(e.getTempUnlockedAt())
                        .tempUnlockedLocation(
                                (e.getTempUnlockedLatitude() != null && e.getTempUnlockedLongitude() != null)
                                        ? Coordinate.of(e.getTempUnlockedLatitude(), e.getTempUnlockedLongitude())
                                        : null
                        )
                        .build())
                .toList();
    }

    private List<TempLockSnapShotRedisEntity> toTempLockRedisEntityEntities(List<TempLockSnapshot> snapshots) {
        if (snapshots == null || snapshots.isEmpty()) return Collections.emptyList();

        return snapshots.stream()
                .map(s -> TempLockSnapShotRedisEntity.builder()
                        .tempLockedAt(s.tempLockedAt())
                        .tempLockedLatitude(s.tempLockedLocation() != null ? s.tempLockedLocation().latitude() : null)
                        .tempLockedLongitude(s.tempLockedLocation() != null ? s.tempLockedLocation().longitude() : null)
                        .tempUnlockedAt(s.tempUnlockedAt())
                        .tempUnlockedLatitude(s.tempUnlockedLocation() != null ? s.tempUnlockedLocation().latitude() : null)
                        .tempUnlockedLongitude(s.tempUnlockedLocation() != null ? s.tempUnlockedLocation().longitude() : null)
                        .build())
                .toList();
    }

    private List<LocationSnapshot> toLocationSnapshots(List<LocationSnapshotRedisEntity> entities) {
        if (entities == null || entities.isEmpty()) return Collections.emptyList();

        return entities.stream()
                .map(e -> LocationSnapshot.builder()
                        .coordinate(
                                (e.getLatitude() != null && e.getLongitude() != null)
                                        ? Coordinate.of(e.getLatitude(), e.getLongitude())
                                        : null
                        )
                        .createdAt(e.getCreatedAt())
                        .build())
                .toList();
    }

    private List<LocationSnapshotRedisEntity> toLocationSnapshotRedisEntities(List<LocationSnapshot> snapshots) {
        if (snapshots == null || snapshots.isEmpty()) return Collections.emptyList();

        return snapshots.stream()
                .map(s -> LocationSnapshotRedisEntity.builder()
                        .latitude(s.coordinate() != null ? s.coordinate().latitude() : null)
                        .longitude(s.coordinate() != null ? s.coordinate().longitude() : null)
                        .createdAt(s.createdAt())
                        .build())
                .toList();
    }

    private DriveRestrictedArea toDriveRestrictedAreaDomain(DriveRestrictedAreaRedisEntity entity) {
        if (entity == null) return DriveRestrictedArea.empty();
        return DriveRestrictedArea.builder()
                .polygonRegion(polygonRegionMapper.toDomain(entity.getPolygonRegion()))
                .build();
    }

    private DriveRestrictedAreaRedisEntity toDriveRestrictedAreaRedisEntity(DriveRestrictedArea area) {
        if (area == null) return null;
        return DriveRestrictedAreaRedisEntity.builder()
                .polygonRegion(polygonRegionMapper.toEntity(area.polygonRegion()))
                .build();
    }

    private List<ReturnableZone> toReturnableZoneDomains(List<ReturnableZoneRedisEntity> entities) {
        if (entities == null || entities.isEmpty()) return Collections.emptyList();
        return entities.stream()
                .map(this::toReturnableZoneDomain)
                .toList();
    }

    private ReturnableZone toReturnableZoneDomain(ReturnableZoneRedisEntity entity) {
        if (entity == null) return ReturnableZone.empty();
        return ReturnableZone.builder()
                .zoneId(entity.getZoneId())
                .polygon(polygonMapper.toDomain(entity.getPolygon()))
                .build();
    }

    private List<ReturnableZoneRedisEntity> toReturnableZoneRedisEntity(List<ReturnableZone> zones) {
        if (zones == null || zones.isEmpty()) return Collections.emptyList();
        return zones.stream()
                .map(this::toReturnableZoneRedisEntity)
                .toList();
    }

    private ReturnableZoneRedisEntity toReturnableZoneRedisEntity(ReturnableZone zone) {
        if (zone == null) return null;
        return ReturnableZoneRedisEntity.builder()
                .zoneId(zone.zoneId())
                .polygon(polygonMapper.toEntity(zone.polygon()))
                .build();
    }
}
