package com.ducbao.inventoryservice.controller;

import com.ducbao.inventoryservice.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
@Slf4j
public class InventoryController {
    private final InventoryService inventoryService;

    @GetMapping(value = "/{sku}")
    public ResponseEntity<?> getInventory(@PathVariable("sku") String sku) {
        inventoryService.getInventory(sku);
        return ResponseEntity.ok().build();
    }
}
