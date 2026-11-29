package com.balkensharing.renewalbalkenv3.common.bootstrap;

import com.balkensharing.renewalbalkenv3.common.annotation.bean.ProviderInboundAdapter;
import com.balkensharing.renewalbalkenv3.common.annotation.bean.ProviderUseCase;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;

@Component
public class ProviderUseCaseRestrictionValidator implements BeanPostProcessor {

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {

        Class<?> beanClass = getOriginalClass(bean);

        validateFields(beanClass);

        return bean;
    }

    /**
     * ============================= PRIVATE METHODS =============================
     */
    private void validateFields(Class<?> beanClass) {

        boolean isProviderAdapter = beanClass.isAnnotationPresent(ProviderInboundAdapter.class);

        for (Field field : beanClass.getDeclaredFields()) {

            Class<?> fieldType = field.getType();
            boolean isProviderUseCase = fieldType.isAnnotationPresent(ProviderUseCase.class);

            // ============================
            // RULE A:
            // ProviderUseCase는 ProviderAdapter 외에서는 사용할 수 없다.
            // ============================
            if (isProviderUseCase && !isProviderAdapter) {
                throw new IllegalStateException("""
                        ❌ ProviderUseCase 사용 규칙 위반!

                        @ProviderUseCase 인터페이스는
                        @ProviderInboundAdapter 클래스 외부에서 사용할 수 없습니다.

                        🚫 잘못된 Bean: %s
                        🚫 잘못된 Field: %s
                        🚫 ProviderUseCase 타입: %s
                        """
                        .formatted(
                                beanClass.getName(),
                                field.getName(),
                                fieldType.getName()
                        ));
            }

            // ============================
            // RULE B:
            // ProviderInboundAdapter 클래스는 ProviderUseCase만 의존해야 함.
            // 즉, ProviderUseCase가 아닌 타입을 DI 받으면 금지.
            // ============================
            if (isProviderAdapter && !isProviderUseCase) {

                if (isInfrastructureField(fieldType)) continue;

                throw new IllegalStateException("""
                        ❌ ProviderAdapter 사용 규칙 위반!

                        @ProviderInboundAdapter 클래스는
                        오직 @ProviderUseCase 만 주입받아야 합니다.

                        🚫 잘못된 Bean: %s
                        🚫 잘못된 Field: %s
                        🚫 Field 타입: %s
                        """.formatted(
                        beanClass.getName(),
                        field.getName(),
                        fieldType.getName()
                ));
            }
        }
    }

    /**
     * 인프라 빈은 검증을 제외해야 함 (Logger, Spring 내부 Bean 등)
     */
    private boolean isInfrastructureField(Class<?> type) {
        return type.getName().startsWith("org.slf4j")
                || type.getName().startsWith("org.springframework")
                || type.getName().startsWith("jakarta.")
                || type.isPrimitive();
    }

    /**
     * Proxy-safe 원본 클래스 추출
     * (AOP / CGLIB 프록시일 경우, 원래 클래스 기준으로 검사해야 함)
     */
    private Class<?> getOriginalClass(Object bean) {
        Class<?> beanClass = bean.getClass();
        String className = beanClass.getName();

        if (className.contains("$$")) {
            return beanClass.getSuperclass();
        }
        return beanClass;
    }
}
