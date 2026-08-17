package com.compliance.dpdpirdai.config;

import com.compliance.dpdpirdai.audit.AuditAspect;
import com.compliance.dpdpirdai.audit.AuditEventRepository;
import com.compliance.dpdpirdai.audit.AuditService;
import com.compliance.dpdpirdai.audit.AuditServiceImpl;
import com.compliance.dpdpirdai.breach.BreachNotificationService;
import com.compliance.dpdpirdai.breach.BreachNotificationServiceImpl;
import com.compliance.dpdpirdai.consent.ConsentAspect;
import com.compliance.dpdpirdai.consent.ConsentRepository;
import com.compliance.dpdpirdai.consent.ConsentService;
import com.compliance.dpdpirdai.consent.ConsentServiceImpl;
import com.compliance.dpdpirdai.crypto.EncryptedStringConverter;
import com.compliance.dpdpirdai.crypto.FieldEncryptor;
import com.compliance.dpdpirdai.crypto.SearchableHasher;
import com.compliance.dpdpirdai.rights.DataPrincipalRightsService;
import com.compliance.dpdpirdai.rights.DataPrincipalRightsServiceImpl;
import com.compliance.dpdpirdai.rights.ErasureHandler;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.util.List;

/**
 * Wires up every bean in the starter. All beans are {@code @ConditionalOnMissingBean}, so
 * supplying your own (e.g. a real {@code BreachNotificationService} that calls the Board's
 * filing channel) simply overrides the default.
 *
 * <p>If your application already declares its own {@code @EntityScan} /
 * {@code @EnableJpaRepositories} with explicit base packages, add
 * {@code com.compliance.dpdpirdai} to those instead of relying on the scan declared here,
 * to avoid duplicate-bean surprises.
 */
@Configuration
@EnableConfigurationProperties(DpdpIrdaiProperties.class)
@EntityScan(basePackages = "com.compliance.dpdpirdai")
@EnableJpaRepositories(basePackages = "com.compliance.dpdpirdai")
public class DpdpIrdaiAutoConfiguration {

    private final DpdpIrdaiProperties properties;

    public DpdpIrdaiAutoConfiguration(DpdpIrdaiProperties properties) {
        this.properties = properties;
    }

    @Bean
    @ConditionalOnMissingBean
    public FieldEncryptor fieldEncryptor() {
        String key = properties.getEncryptionKey();
        if (key == null || key.isBlank()) {
            throw new IllegalStateException(
                    "compliance.dpdp.encryption-key is required. Generate one with "
                            + "FieldEncryptor.generateBase64Key() and store it in a secrets manager.");
        }
        FieldEncryptor encryptor = new FieldEncryptor(key);
        EncryptedStringConverter.configure(encryptor);
        return encryptor;
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "compliance.dpdp", name = "search-hash-key")
    public SearchableHasher searchableHasher() {
        return new SearchableHasher(properties.getSearchHashKey());
    }

    @Bean
    @ConditionalOnMissingBean
    public ConsentService consentService(ConsentRepository consentRepository) {
        return new ConsentServiceImpl(consentRepository);
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "compliance.dpdp", name = "consent-enforcement-enabled",
            havingValue = "true", matchIfMissing = true)
    public ConsentAspect consentAspect(ConsentService consentService) {
        return new ConsentAspect(consentService);
    }

    @Bean
    @ConditionalOnMissingBean
    public AuditService auditService(AuditEventRepository auditEventRepository) {
        return new AuditServiceImpl(auditEventRepository);
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "compliance.dpdp", name = "audit-enabled",
            havingValue = "true", matchIfMissing = true)
    public AuditAspect auditAspect(AuditService auditService) {
        return new AuditAspect(auditService);
    }

    @Bean
    @ConditionalOnMissingBean
    public DataPrincipalRightsService dataPrincipalRightsService(List<ErasureHandler> handlers) {
        return new DataPrincipalRightsServiceImpl(handlers);
    }

    @Bean
    @ConditionalOnMissingBean
    public BreachNotificationService breachNotificationService() {
        return new BreachNotificationServiceImpl();
    }
}
