package com.ducbao.inventoryservice.service;

import com.ducbao.inventoryservice.entity.Inventory;

public interface InventoryService {
    Inventory getInventory(String sku);
}
