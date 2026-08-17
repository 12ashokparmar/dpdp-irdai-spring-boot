package com.compliance.dpdpirdai.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Put on a method that reads or writes personal data to automatically record an
 * {@code AuditEvent} (action, outcome, and — if requested — a summary of arguments).
 * The data-principal id is taken from the first {@code String} argument, if any.
 *
 * <pre>{@code
 * @AuditAccess(action = "VIEW_POLICYHOLDER_PROFILE")
 * public PolicyholderProfile getProfile(String policyholderId) { ... }
 * }</pre>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AuditAccess {

    String action();

    /** If true, a name=value summary of method arguments is stored with the audit event. */
    boolean logArguments() default false;
}
