package com.gpm.operations.domain.enumeration;

/**
 * The WorkOrderEvent enumeration.
 */
public enum WorkOrderEvent {
    START_EXECUTION,
    VERIFY,
    VALIDATE_TECH,
    VALIDATE_RESOURCES,
    TO_FACTURATION,
    FINISH,
    CANCEL,
    RETURN_EXECUTION,
    RETURN_VERIFICATION,
    RETURN_VALIDATION_TECH,
    RETURN_VALIDATION_RESOURCES,
    REACTIVATE,
}
