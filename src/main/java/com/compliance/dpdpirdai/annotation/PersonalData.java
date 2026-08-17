package com.compliance.dpdpirdai.annotation;

import com.compliance.dpdpirdai.enums.DataCategory;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a field as personal data under the DPDP Act. Purely documentary/inventory by
 * default — pair it with {@code @Convert(converter = EncryptedStringConverter.class)}
 * on the field if you want it encrypted at rest, and use {@link PersonalDataInventory}
 * (see the {@code registry} package) to generate a processing-activity report.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface PersonalData {

    DataCategory category() default DataCategory.OTHER;

    /** Documentary flag: whether this field is expected to be stored encrypted. Not self-enforcing. */
    boolean encrypt() default true;

    /** Documentary flag: whether this field should be masked wherever it is logged or displayed. */
    boolean maskInLogs() default true;
}
