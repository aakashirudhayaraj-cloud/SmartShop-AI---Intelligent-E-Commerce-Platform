package com.smartshop.repository;

import com.smartshop.entity.InventoryLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InventoryLogRepository extends JpaRepository<InventoryLog, Long> {
    
    List<InventoryLog> findByProductIdOrderByChangedAtDesc(Long productId);
    
    List<InventoryLog> findByChangedByEmailOrderByChangedAtDesc(String email);
    
    List<InventoryLog> findByChangeTypeOrderByChangedAtDesc(String changeType);
}