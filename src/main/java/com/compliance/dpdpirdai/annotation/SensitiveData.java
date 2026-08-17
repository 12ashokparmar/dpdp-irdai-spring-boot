package com.compliance.dpdpirdai.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Additional marker for fields that warrant tighter handling than ordinary personal
 * data (financial, health, biometric, government IDs). Combine with {@link PersonalData}.
 * Used by {@code PersonalDataInventory} to flag high-risk fields in processing-activity reports.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SensitiveData {

    /** Optional free-text note on why this field is treated as sensitive. */
    String reason() default "";
}
