package br.com.dirceurezende.template.user.infrastructure.config;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.instrumentation.logback.appender.v1_0.OpenTelemetryAppender;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Traces e métricas são auto-configurados pelo Boot; aqui só os ajustes do projeto. */
@Configuration(proxyBeanMethods = false)
class ObservabilityConfig {

    /** O appender do logback-spring.xml precisa receber o SDK para enviar os logs via OTLP. */
    @Bean
    InitializingBean installOpenTelemetryLogAppender(OpenTelemetry openTelemetry) {
        return () -> OpenTelemetryAppender.install(openTelemetry);
    }
}
