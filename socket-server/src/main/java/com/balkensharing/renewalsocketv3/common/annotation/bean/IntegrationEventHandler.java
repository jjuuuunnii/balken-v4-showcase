package com.balkensharing.renewalsocketv3.common.annotation.bean;

import com.balkensharing.renewalsocketv3.common.integration.integrationevent.EIntegrationEventType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface IntegrationEventHandler {
    EIntegrationEventType[] value();
}
