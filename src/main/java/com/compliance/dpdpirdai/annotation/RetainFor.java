package com.compliance.dpdpirdai.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Documentary annotation recording how long an entity's records must be retained and
 * under what regulatory basis. Not self-enforcing — pair with
 * {@code RetentionEnforcer} / {@code IrdaiRetentionCategory} for actual disposal-eligibility checks.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RetainFor {

    int years();

    String basis() default "";
}
