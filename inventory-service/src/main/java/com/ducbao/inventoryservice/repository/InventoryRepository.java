package com.ducbao.inventoryservice.repository;

import com.ducbao.inventoryservice.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, String> {
    Optional<Inventory> findBySku(String sku);

    boolean existsBySku(String sku);
}
