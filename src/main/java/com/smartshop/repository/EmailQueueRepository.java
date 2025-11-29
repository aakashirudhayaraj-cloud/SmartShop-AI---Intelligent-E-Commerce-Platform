package com.smartshop.repository;

import com.smartshop.entity.EmailQueue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EmailQueueRepository extends JpaRepository<EmailQueue, Long> {
    
    List<EmailQueue> findByStatusOrderByCreatedAtAsc(String status);
    
    List<EmailQueue> findByEmailType(String emailType);
    
    List<EmailQueue> findByRecipientEmail(String recipientEmail);
    
    long countByStatus(String status);
}