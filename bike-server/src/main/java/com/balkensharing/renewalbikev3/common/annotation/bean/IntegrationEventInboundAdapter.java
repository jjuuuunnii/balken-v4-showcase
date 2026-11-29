package com.balkensharing.renewalbikev3.common.annotation.bean;

import org.springframework.core.annotation.AliasFor;
import org.springframework.stereotype.Component;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Component
public @interface IntegrationEventInboundAdapter {
    @AliasFor(annotation = Component.class)
    String value() default "";

    String type() default "";
}
