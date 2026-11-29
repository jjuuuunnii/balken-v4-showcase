package com.balkensharing.renewalschedulerv3.common.bootstrap;

import com.balkensharing.renewalschedulerv3.common.annotation.IntegrationEventHandler;
import com.balkensharing.renewalschedulerv3.common.annotation.IntegrationEventInboundAdapter;
import com.balkensharing.renewalschedulerv3.common.integration.integrationevent.EIntegrationEventType;
import com.balkensharing.renewalschedulerv3.common.integration.integrationevent.IntegrationEvent;
import jakarta.annotation.PostConstruct;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.EnumMap;
import java.util.Map;

@Lazy
@Slf4j
@Component
public class IntegrationEventDispatcher implements ApplicationContextAware {

    private ApplicationContext context;

    private final Map<EIntegrationEventType, HandlerInvoker> handlerCache =
            new EnumMap<>(EIntegrationEventType.class);

    private record HandlerInvoker(Object bean, MethodHandle handle) {}

    @Override
    public void setApplicationContext(@NonNull ApplicationContext applicationContext) {
        this.context = applicationContext;
    }

    @PostConstruct
    public void initialize() {
        MethodHandles.Lookup lookup = MethodHandles.lookup();

        context.getBeansWithAnnotation(IntegrationEventInboundAdapter.class)
                .values()
                .forEach(bean -> {

                    for (Method method : bean.getClass().getDeclaredMethods()) {
                        IntegrationEventHandler annotation =
                                method.getAnnotation(IntegrationEventHandler.class);

                        if (annotation == null) continue;

                        for (EIntegrationEventType type : annotation.value()) {
                            if (handlerCache.containsKey(type)) {
                                log.error("❌ Duplicate handler found for eventType={} (existing={}, new={})",
                                        type,
                                        handlerCache.get(type).bean().getClass().getName(),
                                        bean.getClass().getName());
                                throw new IllegalStateException("Duplicate handler for eventType=" + type);
                            }

                            try {
                                method.setAccessible(true);
                                MethodHandle handle = lookup.unreflect(method);

                                handlerCache.put(type, new HandlerInvoker(bean, handle));

                                log.info("🧩 Registered handler [{}] -> {}#{}",
                                        type, bean.getClass().getSimpleName(), method.getName());

                            } catch (IllegalAccessException e) {
                                log.error("⚠️ Failed to register handler for {}", type, e);
                            }
                        }
                    }
                });

        log.info("✅ IntegrationEventDispatcher initialized with {} handlers", handlerCache.size());
    }

    public void dispatch(IntegrationEvent<?> event) throws Throwable {
        if (event == null) {
            log.error("❌ Received null IntegrationEvent. Skip dispatch.");
            return;
        }

        HandlerInvoker invoker = handlerCache.get(event.eventType());

        if (invoker == null) {
            log.warn("⚠️ No handler found for eventType={}", event.eventType());
            return;
        }

        try {
            invoker.handle.invoke(invoker.bean, event);
        } catch (Throwable e) {
            log.error("❌ Failed to handle eventType={} (bean={})",
                    event.eventType(), invoker.bean.getClass(), e);
            throw e;
        }
    }
}
