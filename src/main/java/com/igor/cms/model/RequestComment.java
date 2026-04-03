package com.igor.cms.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing a comment added to a Request.
 * Linked to both a Request and the User who posted it.
 * Automatically tracks creation timestamp.
 */
@Entity
@Table(name = "request_comments")
public class RequestComment {

    // =========================
    // PRIMARY KEY
    // =========================
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =========================
    // RELATIONS
    // =========================
    /**
     * The request this comment belongs to.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id")
    private Request request;

    /**
     * The user who posted the comment.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    // =========================
    // COMMENT DATA
    // =========================
    /**
     * Text of the comment.
     */
    @Column(length = 2000)
    private String message;

    // =========================
    // AUDIT
    // =========================
    /**
     * Timestamp when the comment was created.
     * Automatically set before persisting to DB.
     */
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // =========================
    // GETTERS & SETTERS
    // =========================
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Request getRequest() { return request; }
    public void setRequest(Request request) { this.request = request; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}