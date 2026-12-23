package com.affiliateLink.common.logging;

import ch.qos.logback.classic.Logger;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.instrumentation.logback.appender.v1_0.OpenTelemetryAppender;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

// Sends every log to Grafana, with its trace id
@Component
class OtelLogs {

    private final Logger root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
    private final OpenTelemetryAppender appender = new OpenTelemetryAppender();

    OtelLogs(OpenTelemetry openTelemetry) {
        appender.setOpenTelemetry(openTelemetry);
    }

    @PostConstruct
    void start() {
        appender.setContext(root.getLoggerContext());
        appender.start();
        root.addAppender(appender);
    }

    @PreDestroy
    void stop() {
        root.detachAppender(appender);
        appender.stop();
    }
}
