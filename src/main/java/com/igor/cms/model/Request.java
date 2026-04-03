package com.igor.cms.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Entity representing a Request in the CMS system.
 * Tracks creator, assigned approvers, status, and comments.
 */
@Entity
@Table(name = "requests")
public class Request {

    // =========================
    // PRIMARY KEY
    // =========================
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =========================
    // BASIC INFO
    // =========================
    private String title;

    @Column(length = 2000)
    private String description;

    private String attachment; // optional file reference

    // =========================
    // AUDIT & RELATIONS
    // =========================
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id")
    private User createdBy;

    @Column(nullable = false)
    private String status = "PENDING"; // PENDING, IN_PROGRESS, APPROVED, REJECTED

    private int approvalLevel = 0; // 0: ENGINEER, 1: MANAGER, 2: DPO, 3: DIRECTOR

    // =========================
    // ASSIGNED APPROVERS
    // =========================
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "engineer_id")
    private User engineer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private User manager;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dpo_id")
    private User dpo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "director_id")
    private User director;

    // =========================
    // ACTUAL APPROVALS
    // =========================
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by_engineer_id")
    private User approvedByEngineer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by_manager_id")
    private User approvedByManager;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by_dpo_id")
    private User approvedByDPO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by_director_id")
    private User approvedByDirector;

    // =========================
    // AUDIT TIMESTAMPS
    // =========================
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }
    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }

    // =========================
    // COMMENTS
    // =========================
    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<RequestComment> comments = new HashSet<>();

    // =========================
    // GETTERS & SETTERS
    // =========================
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getAttachment() { return attachment; }
    public void setAttachment(String attachment) { this.attachment = attachment; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getApprovalLevel() { return approvalLevel; }
    public void setApprovalLevel(int approvalLevel) { this.approvalLevel = approvalLevel; }

    public User getEngineer() { return engineer; }
    public void setEngineer(User engineer) { this.engineer = engineer; }

    public User getManager() { return manager; }
    public void setManager(User manager) { this.manager = manager; }

    public User getDpo() { return dpo; }
    public void setDpo(User dpo) { this.dpo = dpo; }

    public User getDirector() { return director; }
    public void setDirector(User director) { this.director = director; }

    public User getApprovedByEngineer() { return approvedByEngineer; }
    public void setApprovedByEngineer(User approvedByEngineer) { this.approvedByEngineer = approvedByEngineer; }

    public User getApprovedByManager() { return approvedByManager; }
    public void setApprovedByManager(User approvedByManager) { this.approvedByManager = approvedByManager; }

    public User getApprovedByDPO() { return approvedByDPO; }
    public void setApprovedByDPO(User approvedByDPO) { this.approvedByDPO = approvedByDPO; }

    public User getApprovedByDirector() { return approvedByDirector; }
    public void setApprovedByDirector(User approvedByDirector) { this.approvedByDirector = approvedByDirector; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public Set<RequestComment> getComments() { return comments; }

    // =========================
    // HELPER METHODS
    // =========================
    public String getCurrentApproverRole() {
        return switch (approvalLevel) {
            case 0 -> "ENGINEER";
            case 1 -> "MANAGER";
            case 2 -> "DPO";
            case 3 -> "DIRECTOR";
            default -> "NONE";
        };
    }

    public String getCurrentApproverName() {
        return switch (approvalLevel) {
            case 0 -> engineer != null ? engineer.getFirstName() + " " + engineer.getLastName() : "Pending";
            case 1 -> manager != null ? manager.getFirstName() + " " + manager.getLastName() : "Pending";
            case 2 -> dpo != null ? dpo.getFirstName() + " " + dpo.getLastName() : "Pending";
            case 3 -> director != null ? director.getFirstName() + " " + director.getLastName() : "Pending";
            default -> "Finished";
        };
    }
}