package com.example.BhaktshieldAI;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {
    // You can add custom queries later if needed, e.g.:
    // List<Alert> findByType(String type);
}



