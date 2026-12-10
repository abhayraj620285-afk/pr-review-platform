package com.prbot.webhook;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedDeliveryRepository extends JpaRepository<ProcessedDelivery, String> {}