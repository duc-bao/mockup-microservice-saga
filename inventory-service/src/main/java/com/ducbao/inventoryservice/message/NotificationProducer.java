package com.ducbao.inventoryservice.message;

import com.ducbao.common.event.InventoryCreateEvent;
import com.ducbao.common.event.NotificationEvent;
import com.ducbao.common.kafka.KafkaMessage;
import com.ducbao.common.kafka.KafkaMessages;
import com.ducbao.common.kafka.KafkaPublishRequest;
import com.ducbao.inventoryservice.entity.Inventory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.notification}")
    private String topic;


    public void publish(Inventory message) {
        InventoryCreateEvent inventoryCreateEvent = InventoryCreateEvent.builder()
                .sku(message.getSku())
                .correlationId(message.getId())
                .quantity(message.getReservedQuantity())
                .build();

        KafkaPublishRequest<InventoryCreateEvent> request = KafkaPublishRequest.<InventoryCreateEvent>builder()
                .topic(topic)
                .key(message.getId())
                .eventType("INVENTORY")
                .aggregateType("INVENTORY")
                .aggregateId(message.getId())
                .version(1)
                .producerService("payment-service")
                .businessAction("CREATE_ORDER")
                .workflow("order-workflow")
                .step("order-created")
                .data(inventoryCreateEvent)
                .attributes(Map.of("correlationId", message.getId()))
                .build();
        KafkaMessage<InventoryCreateEvent> inventoryCreateEventKafkaMessage = KafkaMessages.create(request);
        kafkaTemplate.send(topic, inventoryCreateEventKafkaMessage);
        log.info("Published INVENTORY event. traceId={}, correlationId={}, sku={}",
                inventoryCreateEventKafkaMessage.getPayload().getTrace() == null ? null : inventoryCreateEventKafkaMessage.getPayload().getTrace().getTraceId(),
                message.getId(),
                message.getSku()
        );
    }
}
