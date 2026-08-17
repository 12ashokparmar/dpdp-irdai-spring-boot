package com.compliance.dpdpirdai.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Put on a service method to enforce that an active {@code ConsentRecord} exists for the
 * given purpose before the method runs. Throws {@code ConsentNotGrantedException} otherwise.
 *
 * <p>By default the data-principal id is taken from the method's first argument
 * ({@code #p0}). Use {@link #principalIdExpression()} with a SpEL expression referencing a
 * named parameter (requires {@code -parameters} at compile time, already set in this
 * project's pom) when the id isn't the first argument, e.g. {@code "#customerId"}.
 *
 * <pre>{@code
 * @RequiresConsent(purpose = "CLAIM_PROCESSING")
 * public Claim processClaim(String customerId, ClaimRequest request) { ... }
 * }</pre>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresConsent {

    /** Purpose string that must match what was recorded via {@code ConsentService.recordConsent(...)}. */
    String purpose();

    /** SpEL expression resolving the data-principal id from the method's arguments. */
    String principalIdExpression() default "#p0";
}
