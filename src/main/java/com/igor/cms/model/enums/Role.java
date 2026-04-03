package com.igor.cms.model.enums;

/**
 * Enum representing all possible roles in the system.
 * Stored as string in DB and used for authorization.
 */
public enum Role {
    USER,      // Regular user
    ADMIN,	   // Admin user
    ENGINEER,  // Technical/engineering staff
    MANAGER,   // Manager-level access
    DPO,       // Data Protection Officer
    DIRECTOR   // Executive-level access
}