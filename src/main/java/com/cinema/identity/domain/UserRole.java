package com.cinema.identity.domain;

/**
 * Enumeration of roles that can be assigned to a {@link UserAccount}.
 *
 * <p>Requirements: 1.1, 2.6
 */
public enum UserRole {

    /** Standard registered customer — can browse, reserve, and purchase tickets. */
    CUSTOMER,

    /** Privileged administrator — can manage movies, screenings, and pricing. */
    ADMIN
}
