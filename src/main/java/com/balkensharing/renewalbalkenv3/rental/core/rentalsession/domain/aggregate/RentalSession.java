package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.aggregate;

import com.balkensharing.renewalbalkenv3.common.domain.vo.Coordinate;
import com.balkensharing.renewalbalkenv3.common.exception.definition.ErrorCode;
import com.balkensharing.renewalbalkenv3.common.exception.type.CommonException;
import com.balkensharing.renewalbalkenv3.common.type.ERentalSessionStatus;
import com.balkensharing.renewalbalkenv3.common.type.ESecurityRole;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.DriveRestrictedArea;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.GeoConstraints;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.LocationSnapshot;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.ParkingLocation;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.RentalFareSnapshot;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.RentalInfo;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.ReturnInfo;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.ReturnableZone;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.vo.TempLockSnapshot;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class RentalSession {

    private static final GeoConstraints DEFAULT_GEO_CONSTRAINTS =
            GeoConstraints.of(List.of(), DriveRestrictedArea.empty());

    @EqualsAndHashCode.Include
    private final String bikeId;
    private final Long serviceAreaId;
    private final RentalInfo rentalInfo;
    private final ReturnInfo returnInfo;
    private final RentalFareSnapshot rentalFareSnapshot;

    private final ERentalSessionStatus rentalSessionStatus;

    private final List<TempLockSnapshot> tempLockSnapshots;
    private final List<LocationSnapshot> locationSnapshots;

    private final GeoConstraints geoConstraints;

    @Builder(toBuilder = true)
    private RentalSession(
            String bikeId,
            Long serviceAreaId,
            RentalInfo rentalInfo,
            ReturnInfo returnInfo,
            RentalFareSnapshot rentalFareSnapshot,
            ERentalSessionStatus rentalSessionStatus,
            List<TempLockSnapshot> tempLockSnapshots,
            List<LocationSnapshot> locationSnapshots,
            GeoConstraints geoConstraints
    ) {
        this.bikeId = bikeId;
        this.serviceAreaId = serviceAreaId;
        this.rentalInfo = rentalInfo;
        this.returnInfo = returnInfo;
        this.rentalFareSnapshot = rentalFareSnapshot;
        this.rentalSessionStatus = rentalSessionStatus;
        this.tempLockSnapshots = tempLockSnapshots != null ? List.copyOf(tempLockSnapshots) : List.of();
        this.locationSnapshots = locationSnapshots != null ? List.copyOf(locationSnapshots) : List.of();
        this.geoConstraints = normalizeGeoConstraints(geoConstraints);
    }

    // Rental
    public static RentalSession pendingUserRental(
            String bikeId,
            Long serviceAreaId,
            Long rentalAccountId,
            String name,
            String phone,
            ParkingLocation rentedLocation,
            RentalFareSnapshot rentalFareSnapshot,
            Integer rentedBatteryLevel
    ) {
        return RentalSession.builder()
                .bikeId(bikeId)
                .serviceAreaId(serviceAreaId)
                .rentalInfo(
                        RentalInfo.of(
                                rentalAccountId,
                                name,
                                phone,
                                ESecurityRole.USER,
                                rentedLocation,
                                rentedBatteryLevel
                        )
                )
                .rentalFareSnapshot(rentalFareSnapshot)
                .rentalSessionStatus(ERentalSessionStatus.PENDING_RENTAL)
                .geoConstraints(DEFAULT_GEO_CONSTRAINTS)
                .build();
    }

    public static RentalSession pendingSupervisorRental(
            String bikeId,
            Long serviceAreaId,
            Long rentalAccountId,
            String name,
            String phone,
            ParkingLocation rentedLocation,
            Integer rentedBatteryLevel
    ) {
        return RentalSession.builder()
                .bikeId(bikeId)
                .serviceAreaId(serviceAreaId)
                .rentalInfo(
                        RentalInfo.of(
                                rentalAccountId,
                                name,
                                phone,
                                ESecurityRole.SUPERVISOR,
                                rentedLocation,
                                rentedBatteryLevel
                        )
                )
                .rentalFareSnapshot(RentalFareSnapshot.rentedBySupervisor())
                .rentalSessionStatus(ERentalSessionStatus.PENDING_RENTAL)
                .geoConstraints(DEFAULT_GEO_CONSTRAINTS)
                .build();
    }

    private static GeoConstraints normalizeGeoConstraints(GeoConstraints gc) {
        if (gc == null) return DEFAULT_GEO_CONSTRAINTS;

        List<ReturnableZone> rzList = gc.returnableZones() != null ? gc.returnableZones() : List.of();
        DriveRestrictedArea da = gc.driveRestrictedArea() != null ? gc.driveRestrictedArea() : DriveRestrictedArea.empty();

        if (rzList == gc.returnableZones() && da == gc.driveRestrictedArea()) {
            return gc;
        }
        return GeoConstraints.of(rzList, da);
    }

    public RentalSession updateRentalCoordinate(Coordinate coordinate) {
        return this.toBuilder()
                .rentalInfo(this.rentalInfo.updateRentedLocation(coordinate))
                .rentalSessionStatus(
                        validateTransition(ERentalSessionStatus.RENTAL)
                )
                .build();
    }

    public RentalSession updateGeoConstraints(GeoConstraints geoConstraints) {
        GeoConstraints normalized = normalizeGeoConstraints(geoConstraints);
        if (Objects.equals(this.geoConstraints, normalized)) {
            return this;
        }
        return this.toBuilder()
                .geoConstraints(normalized)
                .build();
    }

    public RentalSession addTimeStampedCoordinate(Coordinate coordinate) {
        List<LocationSnapshot> updated = new ArrayList<>(this.locationSnapshots.size() + 1);
        updated.addAll(this.locationSnapshots);
        updated.add(LocationSnapshot.of(coordinate));
        return this.toBuilder()
                .locationSnapshots(updated)
                .build();
    }

    // Temp Lock
    public RentalSession pendingTempLock() {
        return this.toBuilder()
                .rentalSessionStatus(validateTransition(ERentalSessionStatus.PENDING_TEMP_LOCK))
                .build();
    }

    public RentalSession failureTempLock() {
        return this.toBuilder()
                .rentalSessionStatus(ERentalSessionStatus.RENTAL)
                .build();
    }

    public RentalSession updateTempLockedCoordinate(Coordinate tempLockedLocation) {
        List<TempLockSnapshot> updated = new ArrayList<>(this.tempLockSnapshots.size() + 1);
        updated.addAll(this.tempLockSnapshots);
        updated.add(TempLockSnapshot.lock(tempLockedLocation));
        return this.toBuilder()
                .rentalSessionStatus(validateTransition(ERentalSessionStatus.TEMP_LOCK))
                .tempLockSnapshots(updated)
                .build();
    }

    // Temp Unlock
    public RentalSession pendingTempUnlock() {
        return this.toBuilder()
                .rentalSessionStatus(validateTransition(ERentalSessionStatus.PENDING_TEMP_UNLOCK))
                .build();
    }

    public RentalSession updateTempUnlockedCoordinate(Coordinate unlockLocation) {
        List<TempLockSnapshot> updated = new ArrayList<>(this.tempLockSnapshots);
        if (!updated.isEmpty()) {
            int last = updated.size() - 1;
            updated.set(last, updated.get(last).unlock(unlockLocation));
        }
        return this.toBuilder()
                .rentalSessionStatus(validateTransition(ERentalSessionStatus.RENTAL))
                .tempLockSnapshots(updated)
                .build();
    }

    public RentalSession failureTempUnlock() {
        return this.toBuilder()
                .rentalSessionStatus(ERentalSessionStatus.TEMP_LOCK)
                .build();
    }

    // Return
    public RentalSession pendingUserZoneReturn(
            Long returnAccountId,
            ParkingLocation returnLocation,
            Integer returnBatteryLevel
    ) {
        return this.toBuilder()
                .returnInfo(
                        ReturnInfo.of(
                                returnAccountId,
                                ESecurityRole.USER,
                                returnLocation,
                                returnBatteryLevel
                        )
                )
                .rentalSessionStatus(validateTransition(ERentalSessionStatus.PENDING_ZONE_RETURN))
                .build();
    }

    public RentalSession pendingStationReturn(
            Long returnAccountId,
            ESecurityRole renterRole,
            ParkingLocation returnLocation,
            Integer returnBatteryLevel
    ) {
        return this.toBuilder()
                .returnInfo(
                        ReturnInfo.of(
                                returnAccountId,
                                renterRole,
                                returnLocation,
                                returnBatteryLevel
                        )
                )
                .rentalSessionStatus(validateTransition(ERentalSessionStatus.PENDING_STATION_RETURN))
                .build();
    }

    public RentalSession pendingSupervisorReturn(
            Long returnAccountId,
            ParkingLocation returnLocation,
            Integer returnBatteryLevel
    ) {
        return this.toBuilder()
                .returnInfo(
                        ReturnInfo.of(
                                returnAccountId,
                                ESecurityRole.SUPERVISOR,
                                returnLocation,
                                returnBatteryLevel
                        )
                )
                .rentalSessionStatus(validateTransition(ERentalSessionStatus.PENDING_SUPERVISOR_RETURN))
                .build();
    }

    public RentalSession pendingForceReturnRentedBike(
            Long returnAccountId,
            ESecurityRole returnRole,
            ParkingLocation returnLocation,
            Integer returnBatteryLevel
    ) {
        return this.toBuilder()
                .returnInfo(
                        ReturnInfo.of(
                                returnAccountId,
                                returnRole,
                                returnLocation,
                                returnBatteryLevel
                        )
                )
                .rentalSessionStatus(validateTransition(ERentalSessionStatus.PENDING_FORCE_RETURN_RENTED_BIKE))
                .build();
    }

    public RentalSession updateReturnedCoordinate(Coordinate coordinate) {
        return this.toBuilder()
                .returnInfo(this.returnInfo.updateReturnedLocation(coordinate))
                .build();
    }

    public RentalSession failureReturn() {
        return this.toBuilder()
                .returnInfo(null)
                .rentalSessionStatus(ERentalSessionStatus.RENTAL)
                .build();
    }

    public Optional<String> findContainingReturnableZoneId(Coordinate coordinate) {
        return this.geoConstraints.returnableZones().stream()
                .filter(zone -> zone.polygon().contains(coordinate))
                .map(ReturnableZone::zoneId)
                .findFirst();
    }

    public Optional<String> findContainingReturnableZoneId(String latitude, String longitude) {
        return this.geoConstraints.returnableZones().stream()
                .filter(zone -> zone.polygon().contains(latitude, longitude))
                .map(ReturnableZone::zoneId)
                .findFirst();
    }

    public boolean isCurrentLocationInHubReturnableZone(String hubId) {
        return findContainingReturnableZoneId().filter(zoneId -> zoneId.equals(hubId)).isPresent();
    }

    public Optional<String> findContainingReturnableZoneId() {
        if (this.locationSnapshots.isEmpty()) {
            return Optional.empty();
        }
        Coordinate currentLocation = this.locationSnapshots.getLast().coordinate();
        return findContainingReturnableZoneId(currentLocation);
    }

    public boolean isInsideDriveRestrictedArea(Coordinate coordinate) {
        return this.geoConstraints.driveRestrictedArea().polygonRegion().contains(coordinate);
    }

    public Coordinate getCurrentLocation() {
        if (this.locationSnapshots.isEmpty()) {
            return null;
        }
        return this.locationSnapshots.getLast().coordinate();
    }

    public boolean isInTempLock() {
        return this.rentalSessionStatus == ERentalSessionStatus.TEMP_LOCK
                || this.rentalSessionStatus == ERentalSessionStatus.PENDING_TEMP_UNLOCK;
    }

    public LocalDateTime getLastTempLockTime() {
        if (this.tempLockSnapshots.isEmpty()) {
            return null;
        }
        return this.tempLockSnapshots.getLast().tempLockedAt();
    }

    public boolean isPendingState() {
        return this.rentalSessionStatus.isPendingState();
    }

    public boolean isRentedByUser() {
        return this.rentalInfo.rentalAccountRole() == ESecurityRole.USER;
    }

    public boolean isRentedBySupervisor() {
        return this.rentalInfo.rentalAccountRole() == ESecurityRole.SUPERVISOR;
    }

    public boolean isReturnLocationSlot(){
        return this.returnInfo != null && this.returnInfo.returnedLocation().isSlot();
    }

    public boolean isForceReturn(){
        return this.rentalSessionStatus == ERentalSessionStatus.PENDING_FORCE_RETURN_RENTED_BIKE;
    }

    /**
     * ============================= PRIVATE METHODS =============================
     */
    private ERentalSessionStatus validateTransition(ERentalSessionStatus targetStatus) {
        if (this.rentalSessionStatus.validateTransitionTo(targetStatus)) {
            log.error("Invalid transition: {} -> {}", this.rentalSessionStatus, targetStatus);
            throw new CommonException(ErrorCode.INTERNAL_SERVER_ERROR_IN_RENTAL_SESSION);
        }
        return targetStatus;
    }
}
