package com.gpm.operations.security;

/**
 * Constants for Spring Security authorities.
 */
public final class AuthoritiesConstants {

    public static final String ADMIN = "ROLE_ADMIN";

    public static final String USER = "ROLE_USER";

    public static final String ANONYMOUS = "ROLE_ANONYMOUS";

    public static final String CAN_SEE_PRICE = "ROLE_CAN_SEE_PRICE";

    public static final String CAN_CREATE_WO = "ROLE_Can_Create_WO";

    public static final String CAN_ACTIVATE_WO = "ROLE_CAN_ACTIVATE_WO";

    public static final String CAN_VALIDER_DEMANDE_FINANCIERE = "ROLE_CAN_VALIDER_DEMANDE_FINANCIERE";

    private AuthoritiesConstants() {}
}
