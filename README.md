# DPDP & IRDAI Compliance Spring Boot Starter

Java 17 / Spring Boot 3.x support library for building DPDP Act (India) and IRDAI data-protection
obligations into a Spring app without hand-rolling the plumbing each time: consent management,
field-level encryption, PII masking, audit trails, data-principal rights (access/erasure), breach
notification helpers, and indicative record-retention utilities.

**Not legal advice.** This gives you working code and sane defaults, not a compliance sign-off.
Retention periods, breach-notification timelines, and consent-manager behavior are drawn from the
DPDP Act 2023 / DPDP Rules 2025 and IRDAI regulations as of August 2026 — confirm current
requirements with your legal/compliance team, especially since the DPDP Rules are in a phased
rollout through May 13, 2027.

---

## 1. Add the dependency

Build the jar locally first (see [Building](#building) — Maven Central isn't reachable from this
sandbox, so it ships as source):

```xml
<dependency>
    <groupId>com.compliance</groupId>
    <artifactId>dpdp-irdai-spring-boot-starter</artifactId>
    <version>0.1.0</version>
</dependency>
```

## 2. Configure

```yaml
compliance:
  dpdp:
    encryption-key: ${DPDP_ENCRYPTION_KEY}   # base64, 256-bit — see below
    consent-enforcement-enabled: true
    audit-enabled: true
```

Generate a key once and store it in your secrets manager, not in application.yml:

```java
String key = FieldEncryptor.generateBase64Key();
```

Auto-configuration (`DpdpIrdaiAutoConfiguration`) picks this up via
`org.springframework.boot.autoconfigure.AutoConfiguration.imports`, no `@Import` needed. If your
app already declares its own `@EntityScan` / `@EnableJpaRepositories` with explicit base packages,
add `com.compliance.dpdpirdai` to those instead of relying on the starter's own scan.

## 3. Field-level encryption + masking

```java
@Entity
public class Customer {

    @Id
    private Long id;

    @PersonalData(category = DataCategory.EMAIL)
    @Convert(converter = EncryptedStringConverter.class)
    private String email;

    @PersonalData(category = DataCategory.PHONE)
    @Convert(converter = EncryptedStringConverter.class)
    private String phone;

    @PersonalData(category = DataCategory.GOVERNMENT_ID)
    @SensitiveData(reason = "PAN")
    @Convert(converter = EncryptedStringConverter.class)
    private String panNumber;
}
```

Encryption is AES-256-GCM with a fresh random IV per value. For logs/dashboards, mask instead of
decrypting:

```java
log.info("Customer email: {}", PiiMaskingUtil.maskEmail(customer.getEmail()));
// c******r@example.com
```

### Searching encrypted fields (blind index)

AES-GCM encryption is intentionally non-deterministic (a fresh random IV per value), so
`WHERE email = ?` can never match an encrypted column. To make an encrypted field searchable,
add a deterministic HMAC-SHA256 hash in a second, plain, indexed column via `SearchableHasher`:

```java
@Entity
@Table(indexes = @Index(name = "idx_customers_email_hash", columnList = "email_hash"))
public class Customer {

    @PersonalData(category = DataCategory.EMAIL)
    @Convert(converter = EncryptedStringConverter.class)
    private String email;

    @Column(name = "email_hash", nullable = false) // plain, queryable - not @PersonalData/@Convert
    private String emailHash;
}
```

```java
@Service
class CustomerService {

    private final SearchableHasher searchableHasher;

    void register(String email, ...) {
        customer.setEmailHash(searchableHasher.hash(normalize(email)));
    }

    Customer findByEmail(String email) {
        return customerRepository.findByEmailHash(searchableHasher.hash(normalize(email)))
                .orElseThrow(...);
    }

    private String normalize(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}
```

Enable it with a **separate** key from `encryption-key` (key separation - compromising the hash
key only lets an attacker test guesses, not decrypt anything):

```yaml
compliance:
  dpdp:
    search-hash-key: ${DPDP_SEARCH_HASH_KEY}   # base64, 256-bit — SearchableHasher.generateBase64Key()
```

The `SearchableHasher` bean is opt-in: it's only registered when `search-hash-key` is set, so
existing deployments that don't need to search on encrypted fields are unaffected by upgrading.

Deterministic hashing is an inherent trade-off: identical plaintext always produces the same
hash, so two records sharing a value become correlatable by anyone with read access to the hash
column, even without the key. Reasonable for a unique lookup key like email; think twice before
applying it to a field where equality-correlation itself would be sensitive.

## 4. Consent management

```java
@Service
class ClaimService {

    private final ConsentService consentService;

    // record consent when the customer opts in
    void onConsentGiven(String customerId) {
        consentService.recordConsent(customerId, "CLAIM_PROCESSING", "v1.2", 365);
    }

    // gate a method on active consent — throws ConsentNotGrantedException otherwise
    @RequiresConsent(purpose = "CLAIM_PROCESSING")
    public Claim processClaim(String customerId, ClaimRequest request) {
        ...
    }
}
```

`@RequiresConsent` reads the data-principal id from the method's first argument by default; use
`principalIdExpression = "#customerId"` (SpEL, by parameter name) when it isn't first.

## 5. Audit trail

```java
@AuditAccess(action = "VIEW_POLICYHOLDER_PROFILE", logArguments = true)
public PolicyholderProfile getProfile(String policyholderId) {
    ...
}
```

Every call is recorded as an `AuditEvent` (action, outcome, timestamp, and optionally an
argument summary) — success and failure both get logged, so you have an audit-ready trail of who
accessed what personal data and when.

## 6. Data-principal rights (access & erasure)

Implement one `ErasureHandler` per data domain and register it as a bean — the rights service
auto-collects all of them:

```java
@Component
class PolicyholderErasureHandler implements ErasureHandler {

    public String getHandlerName() { return "POLICYHOLDER_KYC"; }

    public int eraseFor(String dataPrincipalId) {
        // anonymize rather than hard-delete if an independent IRDAI retention
        // obligation (see IrdaiRetentionCategory) outlives this erasure request
        return policyholderRepository.anonymizeByCustomerId(dataPrincipalId);
    }

    public Object exportFor(String dataPrincipalId) {
        return policyholderRepository.findByCustomerId(dataPrincipalId)
                .map(PolicyholderExportDto::from)
                .orElse(null);
    }
}
```

```java
Map<String, Object> exportBundle = dataPrincipalRightsService.handleAccessRequest(customerId);
Map<String, Integer> erasureResult = dataPrincipalRightsService.handleErasureRequest(customerId);
```

## 7. Breach notification

```java
BreachDetails details = new BreachDetails(
        "BR-2026-014", Instant.now(), "Unauthorized access to claims export bucket",
        affectedCustomerIds, "email, phone, claim amount", "misconfigured S3 bucket policy");

breachNotificationService.raiseImmediateAlert(details);      // stage 1: "without delay"
breachNotificationService.submitDetailedReport(details);     // stage 2: due within 72h — BreachClock.boardReportDeadline(...)
breachNotificationService.notifyAffectedPrincipals(details);
```

The default `BreachNotificationServiceImpl` only logs at WARN — supply your own bean (it will
override the default via `@ConditionalOnMissingBean`) wired to your actual Board-filing channel
and notification gateway before you rely on this in production.

## 8. IRDAI retention

```java
LocalDate lastTransaction = policy.getLastTransactionDate();
boolean disposable = RetentionEnforcer.isEligibleForDisposal(lastTransaction, IrdaiRetentionCategory.POLICY_DOCUMENT);
```

`IrdaiRetentionCategory` ships with indicative minimums (10 years for policy/claim/KYC/proposal
records, per the IRDAI Minimum Information Regulations, 2020). These are defaults to start from,
not a substitute for your board-approved records-preservation policy.

## 9. Processing-activity inventory (RoPA-style)

```java
var inventory = new PersonalDataInventory()
        .buildInventory(List.of(Customer.class, Policy.class, Claim.class));
// -> { "com.acme.Customer": [email [EMAIL, encrypted], phone [PHONE, encrypted], ...], ... }
```

A starting point for the processing-activity documentation Data Fiduciaries are expected to
maintain — walks your registered entity classes and lists every `@PersonalData` field.

---

## Building

Maven Central isn't reachable from the environment this was generated in, so the jar wasn't
compiled here — the pure-JDK classes (`FieldEncryptor`, `PiiMaskingUtil`, `BreachClock`,
`RetentionEnforcer`, `PersonalDataInventory`) were compiled and smoke-tested with `javac`/`java`
directly to confirm they're correct; the Spring-dependent classes were reviewed by hand against
the Spring Boot 3.3 / Spring Data JPA APIs but not compiled against real jars. Run this from an
environment with normal internet access:

```bash
mvn clean install
```

That runs the `CryptoUtilsTest` unit tests and installs the jar to your local `~/.m2` repository.
If anything doesn't compile cleanly against your exact Spring Boot version, it's most likely a
minor API drift in `DpdpIrdaiAutoConfiguration` or the two `@Aspect` classes — those are the ones
most sensitive to Spring Boot 3.x point-release changes.

## Module map

| Package | Purpose |
|---|---|
| `annotation` | `@PersonalData`, `@SensitiveData`, `@RequiresConsent`, `@AuditAccess`, `@RetainFor` |
| `consent` | `ConsentRecord` (JPA entity), `ConsentService`, `@RequiresConsent` enforcement aspect |
| `audit` | `AuditEvent` (JPA entity), `AuditService`, `@AuditAccess` logging aspect |
| `crypto` | AES-GCM `FieldEncryptor`, JPA `EncryptedStringConverter`, `PiiMaskingUtil` |
| `rights` | `ErasureHandler` SPI, `DataPrincipalRightsService` (access/erasure fan-out) |
| `breach` | `BreachNotificationService`, `BreachClock` (72-hour DPDP deadline math) |
| `retention` | `IrdaiRetentionCategory`, `RetentionEnforcer` |
| `registry` | `PersonalDataInventory` (RoPA-style field inventory) |
| `config` | `DpdpIrdaiProperties`, `DpdpIrdaiAutoConfiguration` |

## Known gaps to close before production use

- `BreachNotificationServiceImpl` is a logging stub — wire it to your real Board/notification channels.
- `AuditServiceImpl` defaults the actor to `"SYSTEM"` — pass the real principal name in from your
  security context (e.g. wrap the bean and pull it from Spring Security's `Authentication`) if you need it.
- `IrdaiRetentionCategory` periods are indicative — validate every category against your own
  document-preservation policy.
- No DPDP Consent Manager integration yet (`ConsentRecord.consentManagerId` is just a field to
  hang one off later) — Consent Manager registration itself doesn't open until November 2026 under
  the phased DPDP Rules rollout.
