package com.ducbao.common.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

import java.util.Objects;

@JsonDeserialize(builder = NotificationEvent.Builder.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public class NotificationEvent {
    private final String correlationId;
    private final String notificationId;
    private final String message;

    public NotificationEvent(String notificationId, String correlationId, String message) {
        this.notificationId = notificationId;
        this.correlationId = correlationId;
        this.message = message;
    }


    public String getCorrelationId() {
        return correlationId;
    }

    public String getNotificationId() {
        return notificationId;
    }

    public String getMessage() {
        return message;
    }

    private NotificationEvent.Builder builder() {
        return new NotificationEvent.Builder();
    }

    @JsonPOJOBuilder(withPrefix = "")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class Builder {
        private String notificationId;
        private String correlationId;
        private String message;

        private Builder() {
        }

        public NotificationEvent.Builder notificationId(String notificationId) {
            this.notificationId = notificationId;
            return this;
        }

        public NotificationEvent.Builder correlationId(String correlationId) {
            this.correlationId = correlationId;
            return this;
        }

        public NotificationEvent.Builder message(String message) {
            this.message = message;
            return this;
        }

        public NotificationEvent build() {
            Objects.requireNonNull(notificationId, "notificationId must not be null");
            Objects.requireNonNull(correlationId, "correlationId must not be null");
            Objects.requireNonNull(message, "message must not be null");
            return new NotificationEvent(notificationId, correlationId, message);
        }
    }
}
