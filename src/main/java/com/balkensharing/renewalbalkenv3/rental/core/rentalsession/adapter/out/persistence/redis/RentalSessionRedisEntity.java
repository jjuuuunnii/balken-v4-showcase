package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.persistence.redis;

import com.balkensharing.renewalbalkenv3.common.type.ERentalSessionStatus;
import com.balkensharing.renewalbalkenv3.common.type.ESecurityRole;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RentalSessionRedisEntity implements Serializable {

    @Id
    @JsonProperty("bike_id")
    private String bikeId;

    @JsonProperty("service_area_id")
    private Long serviceAreaId;

    @JsonProperty("rental_account_id")
    private Long rentalAccountId;

    @JsonProperty("rental_account_name")
    private String rentalAccountName;

    @JsonProperty("rental_account_phone")
    private String rentalAccountPhone;

    @JsonProperty("rental_account_role")
    private ESecurityRole rentalAccountRole;

    @JsonProperty("rented_location")
    private ParkingLocationRedisEntity rentedLocation;

    @JsonProperty("rented_battery_level")
    private Integer rentedBatteryLevel;

    @JsonProperty("rented_at")
    private LocalDateTime rentedAt;

    @JsonProperty("return_account_id")
    private Long returnAccountId;

    @JsonProperty("return_account_role")
    private ESecurityRole returnAccountRole;

    @JsonProperty("returned_location")
    private ParkingLocationRedisEntity returnedLocation;

    @JsonProperty("returned_battery_level")
    private Integer returnedBatteryLevel;

    @JsonProperty("returned_at")
    private LocalDateTime returnedAt;

    @JsonProperty("unlock_amount")
    private Integer unlockAmount;

    @JsonProperty("per_minute_amount")
    private Integer perMinuteAmount;

    @JsonProperty("rental_session_status")
    private ERentalSessionStatus rentalSessionStatus;

    @JsonProperty("temp_lock_snapshots")
    private List<TempLockSnapShotRedisEntity> tempLockSnapshots;

    @JsonProperty("location_snapshots")
    private List<LocationSnapshotRedisEntity> locationSnapshots;

    @JsonProperty("drive_restricted_area")
    private DriveRestrictedAreaRedisEntity driveRestrictedArea;

    @JsonProperty("returnable_zone")
    private List<ReturnableZoneRedisEntity> returnableZone;

    @Builder
    public RentalSessionRedisEntity(
            String bikeId,
            Long serviceAreaId,
            Long rentalAccountId,
            String rentalAccountName,
            String rentalAccountPhone,
            ESecurityRole rentalAccountRole,
            ParkingLocationRedisEntity rentedLocation,
            Integer rentedBatteryLevel,
            LocalDateTime rentedAt,
            Long returnAccountId,
            ESecurityRole returnAccountRole,
            ParkingLocationRedisEntity returnedLocation,
            Integer returnedBatteryLevel,
            LocalDateTime returnedAt,
            Integer unlockAmount,
            Integer perMinuteAmount,
            ERentalSessionStatus rentalSessionStatus,
            List<TempLockSnapShotRedisEntity> tempLockSnapshots,
            List<LocationSnapshotRedisEntity> locationSnapshots,
            DriveRestrictedAreaRedisEntity driveRestrictedArea,
            List<ReturnableZoneRedisEntity> returnableZones
    ) {
        this.bikeId = bikeId;
        this.serviceAreaId = serviceAreaId;
        this.rentalAccountName = rentalAccountName;
        this.rentalAccountPhone = rentalAccountPhone;
        this.rentalAccountId = rentalAccountId;
        this.rentalAccountRole = rentalAccountRole;
        this.rentedLocation = rentedLocation;
        this.rentedBatteryLevel = rentedBatteryLevel;
        this.rentedAt = rentedAt;
        this.returnAccountId = returnAccountId;
        this.returnAccountRole = returnAccountRole;
        this.returnedLocation = returnedLocation;
        this.returnedBatteryLevel = returnedBatteryLevel;
        this.returnedAt = returnedAt;
        this.unlockAmount = unlockAmount;
        this.perMinuteAmount = perMinuteAmount;
        this.rentalSessionStatus = rentalSessionStatus;
        this.tempLockSnapshots = tempLockSnapshots;
        this.locationSnapshots = locationSnapshots;
        this.driveRestrictedArea = driveRestrictedArea;
        this.returnableZone = returnableZones;
    }
}

