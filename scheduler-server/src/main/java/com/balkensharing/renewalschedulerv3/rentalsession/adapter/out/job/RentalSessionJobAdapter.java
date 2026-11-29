package com.balkensharing.renewalschedulerv3.rentalsession.adapter.out.job;

import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.RentalSessionJobPort;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.RegisterRentalMidConditionFailureInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.RegisterReturnMidConditionFailureInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.RegisterTempLockMidConditionFailureInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.RegisterTempUnlockMidConditionFailureInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.ScheduleBikeRequestedLocationInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.ScheduleCalculateExpectedAmountInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.UnregisterRentalMidConditionFailureInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.UnregisterReturnMidConditionFailureInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.UnregisterScheduleBikeRequestedLocationInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.UnregisterScheduleCalculateFareInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.UnregisterTempLockMidConditionFailureInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.UnregisterTempUnlockMidConditionFailureInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.service.HandleRentalMidConditionFailureService;
import com.balkensharing.renewalschedulerv3.rentalsession.application.service.HandleReturnMidConditionFailureService;
import com.balkensharing.renewalschedulerv3.rentalsession.application.service.HandleTempLockMidConditionFailureService;
import com.balkensharing.renewalschedulerv3.rentalsession.application.service.HandleTempUnlockMidConditionFailureService;
import com.balkensharing.renewalschedulerv3.rentalsession.application.service.PublishBikeRequestedLocationMqttCommandService;
import com.balkensharing.renewalschedulerv3.rentalsession.application.service.PublishCalculateExpectedAmountService;
import lombok.RequiredArgsConstructor;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Date;

@Component
@RequiredArgsConstructor
public class RentalSessionJobAdapter implements
        RentalSessionJobPort {
    private final static String RENTAL_REQUEST_JOB_KEY_PREFIX = "_RENTAL_REQUEST_JOB";
    private final static String RENTAL_REQUEST_TRIGGER_KEY_PREFIX = "_RENTAL_REQUEST_TRIGGER";
    private final static String REQUESTED_LOCATION_JOB_KEY_PREFIX = "_REQUESTED_LOCATION_JOB";
    private final static String REQUESTED_LOCATION_TRIGGER_KEY_PREFIX = "_REQUESTED_LOCATION_TRIGGER";
    private final static String TEMP_LOCK_JOB_KEY_PREFIX = "_TEMP_LOCK_JOB";
    private final static String TEMP_LOCK_TRIGGER_KEY_PREFIX = "_TEMP_LOCK_TRIGGER";
    private final static String TEMP_UNLOCK_JOB_KEY_PREFIX = "_TEMP_UNLOCK_JOB";
    private final static String TEMP_UNLOCK_TRIGGER_KEY_PREFIX = "_TEMP_UNLOCK_TRIGGER";
    private final static String RETURN_JOB_KEY_PREFIX = "_RETURN_JOB";
    private final static String RETURN_TRIGGER_KEY_PREFIX = "_RETURN_TRIGGER";
    private final static String CALCULATE_FARE_JOB_KEY_PREFIX = "_CALCULATE_FARE_JOB";
    private final static String CALCULATE_FARE_TRIGGER_KEY_PREFIX = "_CALCULATE_FARE_TRIGGER";
    private final Scheduler scheduler;

    @Override
    public void registerRentalMidConditionFailure(RegisterRentalMidConditionFailureInput input) {

        Date startAt = Date.from(Instant.now().plusSeconds(input.getDelayInSeconds()));

        JobDetail jobDetail = JobBuilder.newJob(HandleRentalMidConditionFailureService.class)
                .withIdentity(
                        JobKey.jobKey(
                                getRentalRequestJobKey(input.getBikeId())
                        )
                )
                .usingJobData("bikeId", input.getBikeId())
                .build();

        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(
                        TriggerKey.triggerKey(
                                getRentalRequestTriggerKey(input.getBikeId())
                        )
                )
                .startAt(startAt)
                .build();

        try {
            scheduler.scheduleJob(jobDetail, trigger);
        } catch (SchedulerException e) {
            throw new RuntimeException("Job 등록 실패", e);
        }
    }

    @Override
    public void registerTempLockMidConditionFailure(RegisterTempLockMidConditionFailureInput input) {
        Date startAt = Date.from(Instant.now().plusSeconds(input.getDelayInSeconds()));

        JobDetail jobDetail = JobBuilder.newJob(HandleTempLockMidConditionFailureService.class)
                .withIdentity(
                        JobKey.jobKey(
                                getTempLockJobKey(input.getBikeId())
                        )
                )
                .usingJobData("bikeId", input.getBikeId())
                .usingJobData("accountId", input.getAccountId())
                .build();

        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(
                        TriggerKey.triggerKey(
                                getTempLockTriggerKey(input.getBikeId())
                        )
                )
                .startAt(startAt)
                .build();

        try {
            scheduler.scheduleJob(jobDetail, trigger);
        } catch (SchedulerException e) {
            throw new RuntimeException("Job 등록 실패", e);
        }
    }

    @Override
    public void registerTempUnlockMidConditionFailure(RegisterTempUnlockMidConditionFailureInput input) {
        Date startAt = Date.from(Instant.now().plusSeconds(input.getDelayInSeconds()));

        JobDetail jobDetail = JobBuilder.newJob(HandleTempUnlockMidConditionFailureService.class)
                .withIdentity(
                        JobKey.jobKey(
                                getTempUnlockJobKey(input.getBikeId())
                        )
                )
                .usingJobData("bikeId", input.getBikeId())
                .usingJobData("accountId", input.getAccountId())
                .build();

        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(
                        TriggerKey.triggerKey(
                                getTempUnlockTriggerKey(input.getBikeId())
                        )
                )
                .startAt(startAt)
                .build();

        try {
            scheduler.scheduleJob(jobDetail, trigger);
        } catch (SchedulerException e) {
            throw new RuntimeException("Job 등록 실패", e);
        }
    }

    @Override
    public void registerReturnMidConditionFailure(RegisterReturnMidConditionFailureInput input) {
        Date startAt = Date.from(Instant.now().plusSeconds(input.getDelayInSeconds()));

        JobDetail jobDetail = JobBuilder.newJob(HandleReturnMidConditionFailureService.class)
                .withIdentity(
                        JobKey.jobKey(
                                getReturnJobKey(input.getBikeId())
                        )
                )
                .usingJobData("bikeId", input.getBikeId())
                .usingJobData("accountId", input.getAccountId())
                .build();

        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(
                        TriggerKey.triggerKey(
                                getReturnTriggerKey(input.getBikeId())
                        )
                )
                .startAt(startAt)
                .build();

        try {
            scheduler.scheduleJob(jobDetail, trigger);
        } catch (SchedulerException e) {
            throw new RuntimeException("Job 등록 실패", e);
        }
    }

    @Override
    public void unregisterRentalMidConditionFailure(UnregisterRentalMidConditionFailureInput input) {
        try {
            scheduler.deleteJob(
                    JobKey.jobKey(
                            getRentalRequestJobKey(input.getBikeId())
                    )
            );
            scheduler.unscheduleJob(
                    TriggerKey.triggerKey(
                            getRentalRequestTriggerKey(input.getBikeId())
                    )
            );
        } catch (SchedulerException e) {
            throw new RuntimeException("Job 삭제 실패", e);
        }
    }

    @Override
    public void unregisterTempLockMidConditionFailure(UnregisterTempLockMidConditionFailureInput input) {
        try {
            scheduler.deleteJob(
                    JobKey.jobKey(
                            getTempLockJobKey(input.getBikeId())
                    )
            );
            scheduler.unscheduleJob(
                    TriggerKey.triggerKey(
                            getTempLockTriggerKey(input.getBikeId())
                    )
            );
        } catch (SchedulerException e) {
            throw new RuntimeException("Job 삭제 실패", e);
        }
    }

    @Override
    public void unregisterTempUnlockMidConditionFailure(UnregisterTempUnlockMidConditionFailureInput input) {
        try {
            scheduler.deleteJob(
                    JobKey.jobKey(
                            getTempUnlockJobKey(input.getBikeId())
                    )
            );
            scheduler.unscheduleJob(
                    TriggerKey.triggerKey(
                            getTempUnlockTriggerKey(input.getBikeId())
                    )
            );
        } catch (SchedulerException e) {
            throw new RuntimeException("Job 삭제 실패", e);
        }
    }

    @Override
    public void unregisterReturnMidConditionFailure(UnregisterReturnMidConditionFailureInput input) {
        try {
            scheduler.deleteJob(
                    JobKey.jobKey(
                            getReturnJobKey(input.getBikeId())
                    )
            );
            scheduler.unscheduleJob(
                    TriggerKey.triggerKey(
                            getReturnTriggerKey(input.getBikeId())
                    )
            );
        } catch (SchedulerException e) {
            throw new RuntimeException("Job 삭제 실패", e);
        }
    }

    @Override
    public void scheduleBikeRequestedLocationJob(ScheduleBikeRequestedLocationInput input) {
        Date startAt = Date.from(
                Instant.now().plusSeconds(input.getStartDelaySeconds())
        );

        JobDetail jobDetail = JobBuilder.newJob(PublishBikeRequestedLocationMqttCommandService.class)
                .withIdentity(
                        JobKey.jobKey(
                                getRequestedLocationJobKey(input.getBikeId())
                        )
                )
                .usingJobData("bikeId", input.getBikeId())
                .build();

        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(
                        TriggerKey.triggerKey(
                                getRequestedLocationTriggerKey(input.getBikeId())
                        )
                )
                .startAt(startAt)
                .withSchedule(
                        SimpleScheduleBuilder.simpleSchedule()
                                .withIntervalInSeconds(input.getIntervalSeconds())
                                .repeatForever()
                )
                .build();

        try {
            scheduler.scheduleJob(jobDetail, trigger);
        } catch (SchedulerException e) {
            throw new RuntimeException("Job 등록 실패", e);
        }
    }

    @Override
    public void scheduleCalculateExpectedAmountJob(ScheduleCalculateExpectedAmountInput input) {

        JobDetail jobDetail = JobBuilder.newJob(PublishCalculateExpectedAmountService.class)
                .withIdentity(
                        JobKey.jobKey(
                                getCalculateFareJobKey(input.getBikeId())
                        )
                )
                .usingJobData("bikeId", input.getBikeId())
                .usingJobData("renterAccountId", input.getRenterAccountId())
                .build();

        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(
                        TriggerKey.triggerKey(
                                getCalculateFareTriggerKey(input.getBikeId())
                        )
                )
                .startNow()
                .withSchedule(
                        SimpleScheduleBuilder.simpleSchedule()
                                .withIntervalInSeconds(input.getIntervalSeconds())
                                .repeatForever()
                )
                .build();

        try {
            scheduler.scheduleJob(jobDetail, trigger);
        } catch (SchedulerException e) {
            throw new RuntimeException("Job 등록 실패", e);
        }
    }

    @Override
    public void unregisterBikeRequestedLocationJob(UnregisterScheduleBikeRequestedLocationInput input) {
        try {
            scheduler.deleteJob(
                    JobKey.jobKey(
                            getRequestedLocationJobKey(input.getBikeId())
                    )
            );
            scheduler.unscheduleJob(
                    TriggerKey.triggerKey(
                            getRequestedLocationTriggerKey(input.getBikeId())
                    )
            );
        } catch (SchedulerException e) {
            throw new RuntimeException("Job 삭제 실패", e);
        }
    }

    @Override
    public void unregisterCalculateFareJob(UnregisterScheduleCalculateFareInput input) {
        try {
            scheduler.deleteJob(
                    JobKey.jobKey(
                            getCalculateFareJobKey(input.getBikeId())
                    )
            );
            scheduler.unscheduleJob(
                    TriggerKey.triggerKey(
                            getCalculateFareTriggerKey(input.getBikeId())
                    )
            );
        } catch (SchedulerException e) {
            throw new RuntimeException("Job 삭제 실패", e);
        }
    }

    /**
     * ============================= PRIVATE METHODS =============================
     */
    private String getRentalRequestJobKey(String bikeId) {
        return bikeId + RENTAL_REQUEST_JOB_KEY_PREFIX;
    }

    private String getRentalRequestTriggerKey(String bikeId) {
        return bikeId + RENTAL_REQUEST_TRIGGER_KEY_PREFIX;
    }

    private String getTempLockJobKey(String bikeId) {
        return bikeId + TEMP_LOCK_JOB_KEY_PREFIX;
    }

    private String getTempLockTriggerKey(String bikeId) {
        return bikeId + TEMP_LOCK_TRIGGER_KEY_PREFIX;
    }

    private String getTempUnlockJobKey(String bikeId) {
        return bikeId + TEMP_UNLOCK_JOB_KEY_PREFIX;
    }

    private String getTempUnlockTriggerKey(String bikeId) {
        return bikeId + TEMP_UNLOCK_TRIGGER_KEY_PREFIX;
    }

    private String getRequestedLocationJobKey(String bikeId) {
        return bikeId + REQUESTED_LOCATION_JOB_KEY_PREFIX;
    }

    private String getRequestedLocationTriggerKey(String bikeId) {
        return bikeId + REQUESTED_LOCATION_TRIGGER_KEY_PREFIX;
    }

    private String getReturnJobKey(String bikeId) {
        return bikeId + RETURN_JOB_KEY_PREFIX;
    }

    private String getReturnTriggerKey(String bikeId) {
        return bikeId + RETURN_TRIGGER_KEY_PREFIX;
    }

    private String getCalculateFareJobKey(String bikeId) {
        return bikeId + CALCULATE_FARE_JOB_KEY_PREFIX;
    }

    private String getCalculateFareTriggerKey(String bikeId) {
        return bikeId + CALCULATE_FARE_TRIGGER_KEY_PREFIX;
    }
}
