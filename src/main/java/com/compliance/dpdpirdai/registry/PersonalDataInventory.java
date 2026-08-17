package com.compliance.dpdpirdai.registry;

import com.compliance.dpdpirdai.annotation.PersonalData;
import com.compliance.dpdpirdai.annotation.SensitiveData;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds a Records-of-Processing-Activities (RoPA) style inventory of {@code @PersonalData}
 * fields across the entity classes you register — a starting point for the
 * processing-activity documentation Data Fiduciaries are expected to maintain under the
 * DPDP Act.
 *
 * <pre>{@code
 * var inventory = new PersonalDataInventory()
 *     .buildInventory(List.of(Customer.class, Policy.class, Claim.class));
 * }</pre>
 */
public class PersonalDataInventory {

    public static class FieldInfo {
        public final String fieldName;
        public final String category;
        public final boolean sensitive;
        public final boolean expectedEncrypted;

        public FieldInfo(String fieldName, String category, boolean sensitive, boolean expectedEncrypted) {
            this.fieldName = fieldName;
            this.category = category;
            this.sensitive = sensitive;
            this.expectedEncrypted = expectedEncrypted;
        }

        @Override
        public String toString() {
            return fieldName + " [" + category + (sensitive ? ", sensitive" : "")
                    + (expectedEncrypted ? ", encrypted" : "") + "]";
        }
    }

    public Map<String, List<FieldInfo>> buildInventory(List<Class<?>> entityClasses) {
        Map<String, List<FieldInfo>> inventory = new LinkedHashMap<>();
        for (Class<?> clazz : entityClasses) {
            List<FieldInfo> fields = new ArrayList<>();
            for (Field field : clazz.getDeclaredFields()) {
                PersonalData pd = field.getAnnotation(PersonalData.class);
                if (pd == null) {
                    continue;
                }
                boolean sensitive = field.isAnnotationPresent(SensitiveData.class);
                fields.add(new FieldInfo(field.getName(), pd.category().name(), sensitive, pd.encrypt()));
            }
            if (!fields.isEmpty()) {
                inventory.put(clazz.getName(), fields);
            }
        }
        return inventory;
    }
}
