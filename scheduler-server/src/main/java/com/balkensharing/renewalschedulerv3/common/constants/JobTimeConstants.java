package com.balkensharing.renewalschedulerv3.common.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class JobTimeConstants {

    public static final int UNRESPONSIVE_RENTAL_REQUEST_DELAY_SECONDS = 10;
    public static final int UNRESPONSIVE_TEMP_LOCK_REQUEST_DELAY_SECONDS = 10;
    public static final int UNRESPONSIVE_TEMP_UNLOCK_REQUEST_DELAY_SECONDS = 10;
    public static final int UNRESPONSIVE_RETURN_REQUEST_DELAY_SECONDS = 10;
    public static final int REQUESTED_LOCATION_START_DELAY_SECONDS = 5;
    public static final int REQUESTED_LOCATION_INTERVAL_SECONDS = 15;

    public static final int REBALANCING_REQUESTED_LOCATION_START_DELAY_SECONDS = 5;
    public static final int REBALANCING_REQUESTED_LOCATION_INTERVAL_SECONDS = 15;
}
