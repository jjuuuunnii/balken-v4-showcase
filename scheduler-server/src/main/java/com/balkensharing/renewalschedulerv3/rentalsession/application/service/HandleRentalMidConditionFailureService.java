package com.balkensharing.renewalschedulerv3.rentalsession.application.service;

import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.PublishKafkaMessagePort;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.PublishRentalMidConditionFailureInput;
import lombok.RequiredArgsConstructor;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HandleRentalMidConditionFailureService implements Job {

    private final PublishKafkaMessagePort publishKafkaMessagePort;

    @Override
    public void execute(JobExecutionContext context) {
        JobDataMap jobDataMap = context.getJobDetail().getJobDataMap();

        String bikeId = jobDataMap.getString("bikeId");

        publishKafkaMessagePort.publishRentalMidConditionFailure(
                PublishRentalMidConditionFailureInput.of(
                        bikeId
                )
        );
    }
}
