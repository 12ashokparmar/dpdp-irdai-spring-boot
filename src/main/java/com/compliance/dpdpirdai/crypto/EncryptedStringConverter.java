package com.compliance.dpdpirdai.crypto;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Drop this on any {@code @PersonalData} entity field to encrypt it at rest:
 *
 * <pre>{@code
 * @PersonalData(category = DataCategory.EMAIL)
 * @Convert(converter = EncryptedStringConverter.class)
 * private String email;
 * }</pre>
 *
 * <p>JPA providers instantiate converters directly (not through Spring), so this class
 * uses a static holder that {@code DpdpIrdaiAutoConfiguration} populates once at startup
 * with the Spring-managed {@link FieldEncryptor}. This is a standard, well-understood
 * workaround for wiring Spring beans into JPA converters — not a global-mutable-state
 * shortcut you should replicate elsewhere in the app.
 */
@Converter
public class EncryptedStringConverter implements AttributeConverter<String, String> {

    private static volatile FieldEncryptor fieldEncryptor;

    public static void configure(FieldEncryptor encryptor) {
        fieldEncryptor = encryptor;
    }

    @Override
    public String convertToDatabaseColumn(String attribute) {
        return encryptor().encrypt(attribute);
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        return encryptor().decrypt(dbData);
    }

    private FieldEncryptor encryptor() {
        FieldEncryptor encryptor = fieldEncryptor;
        if (encryptor == null) {
            throw new IllegalStateException(
                    "EncryptedStringConverter used before DpdpIrdaiAutoConfiguration ran. Ensure "
                            + "compliance.dpdp.encryption-key is set and this starter is on the classpath.");
        }
        return encryptor;
    }
}
