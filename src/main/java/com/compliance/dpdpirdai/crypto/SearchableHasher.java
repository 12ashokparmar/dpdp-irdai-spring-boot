package com.compliance.dpdpirdai.crypto;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

/**
 * Deterministic HMAC-SHA256 "blind index" for searching fields that are otherwise
 * stored via {@link FieldEncryptor}. AES-GCM encryption is intentionally
 * non-deterministic (a fresh random IV per value), so the encrypted column itself can
 * never be matched with SQL equality. This produces a separate, deterministic hash —
 * store it in its own plain, indexed column and query against that instead.
 *
 * <p>Uses a separate key from {@code compliance.dpdp.encryption-key} by design (key
 * separation): compromising the hash key only lets an attacker test guesses against
 * known hashes, not decrypt anything encrypted with {@link FieldEncryptor}.
 *
 * <p>Deterministic hashing is an inherent trade-off — identical plaintext always
 * produces the same hash, so two records sharing a value become correlatable by
 * anyone with read access to the hash column, even without the key. Reasonable for a
 * unique lookup key such as an email address; think twice before applying it to a
 * field where equality-correlation itself would be sensitive.
 */
public class SearchableHasher {

    private static final String ALGORITHM = "HmacSHA256";
    private static final int MIN_KEY_BYTES = 32;

    private final SecretKeySpec key;

    public SearchableHasher(String base64Key) {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        if (keyBytes.length < MIN_KEY_BYTES) {
            throw new IllegalArgumentException(
                    "compliance.dpdp.search-hash-key must decode to at least " + MIN_KEY_BYTES
                            + " bytes. Generate one with SearchableHasher.generateBase64Key().");
        }
        this.key = new SecretKeySpec(keyBytes, ALGORITHM);
    }

    /** Computes the deterministic hash to store in / query against a blind-index column. */
    public String hash(String plainText) {
        if (plainText == null) {
            return null;
        }
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(key);
            byte[] result = mac.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(result);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to hash value for searchable index", e);
        }
    }

    /** Generates a fresh base64-encoded 256-bit key — run once, store the output in a secrets manager. */
    public static String generateBase64Key() {
        byte[] key = new byte[MIN_KEY_BYTES];
        new SecureRandom().nextBytes(key);
        return Base64.getEncoder().encodeToString(key);
    }
}
