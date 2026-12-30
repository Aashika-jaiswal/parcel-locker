package com.example.parcel.locker;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
@Entity
@Table(name = "parcel")
public class Parcel {

    public enum Status { waiting, collected, expired, returned }
    // id: same as before
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long recipientId;   // Spring maps this to recipient_id
    private Long agentId;
    private Long lockerId;

    // status: enum field, with a default
    @Enumerated(EnumType.STRING)
    private Status status = Status.waiting;


    private LocalDateTime droppedAt;
    private LocalDateTime pickedUpAt;   // stays null until pickup
    private LocalDateTime expiresAt;      // stays null until expiration
    // getters and setters
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public Long getRecipientId() {
        return recipientId;
    }
    public void setRecipientId(Long recipientId) {
        this.recipientId = recipientId;
    }
    public Long getAgentId() {
        return agentId;
    }
    public void setAgentId(Long agentId) {
        this.agentId = agentId;
    }
    public Long getLockerId() {
        return lockerId;
    }
    public void setLockerId(Long lockerId) {
        this.lockerId = lockerId;
    }
    public Status getStatus() {
        return status;
    }
    public void setStatus(Status status) {
        this.status = status;
    }
    public LocalDateTime getDroppedAt() {
        return droppedAt;
    }
    public void setDroppedAt(LocalDateTime droppedAt) {
        this.droppedAt = droppedAt;
    }
    public LocalDateTime getPickedUpAt() {
        return pickedUpAt;
    }
    public void setPickedUpAt(LocalDateTime pickedUpAt) {
        this.pickedUpAt = pickedUpAt;
    }
    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }   

}