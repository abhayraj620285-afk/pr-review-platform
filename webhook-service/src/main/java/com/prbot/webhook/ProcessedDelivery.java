package com.prbot.webhook;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "processed_deliveries")
public class ProcessedDelivery {

    @Id
    private String deliveryId;
    private Instant receivedAt;

    protected ProcessedDelivery() {}

    public ProcessedDelivery(String deliveryId) {
        this.deliveryId = deliveryId;
        this.receivedAt = Instant.now();
    }

    public String getDeliveryId() { return deliveryId; }
    public Instant getReceivedAt() { return receivedAt; }
}