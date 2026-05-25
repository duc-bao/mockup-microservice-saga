package com.ducbao.inventoryservice.service.impl;

import com.ducbao.common.trace.TraceHeaders;
import com.ducbao.inventoryservice.entity.Inventory;
import com.ducbao.inventoryservice.message.NotificationProducer;
import com.ducbao.inventoryservice.repository.InventoryRepository;
import com.ducbao.inventoryservice.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService {
    private final InventoryRepository inventoryRepository;
    private final NotificationProducer notificationProducer;

    @Override
    public Inventory getInventory(String sku) {
        Inventory inventory = Inventory.builder()
                .sku("ACB")
                .id(MDC.get(TraceHeaders.CORRELATION_ID))
                .reservedQuantity(10)
                .build();
        log.info("getInventory with sku={}, id={}, quantity={}", sku, inventory.getId(), inventory.getReservedQuantity());
        notificationProducer.publish(inventory);
        return null;
    }
}
