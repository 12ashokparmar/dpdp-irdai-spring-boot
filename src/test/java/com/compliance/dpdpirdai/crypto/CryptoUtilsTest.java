package com.compliance.dpdpirdai.crypto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CryptoUtilsTest {

    @Test
    void encryptThenDecryptReturnsOriginalValue() {
        FieldEncryptor encryptor = new FieldEncryptor(FieldEncryptor.generateBase64Key());
        String original = "customer@example.com";

        String cipherText = encryptor.encrypt(original);

        assertThat(cipherText).isNotEqualTo(original);
        assertThat(encryptor.decrypt(cipherText)).isEqualTo(original);
    }

    @Test
    void sameValueEncryptsDifferentlyEachTime() {
        FieldEncryptor encryptor = new FieldEncryptor(FieldEncryptor.generateBase64Key());
        String value = "9876543210";

        assertThat(encryptor.encrypt(value)).isNotEqualTo(encryptor.encrypt(value));
    }

    @Test
    void maskingHelpersHideAllButASmallSuffix() {
        assertThat(PiiMaskingUtil.maskEmail("customer@example.com")).isEqualTo("c******r@example.com");
        assertThat(PiiMaskingUtil.maskPhone("9876543210")).isEqualTo("******3210");
        assertThat(PiiMaskingUtil.maskPan("ABCDE1234F")).isEqualTo("AB****234F");
        assertThat(PiiMaskingUtil.maskAadhaar("123456789012")).isEqualTo("XXXX-XXXX-9012");
    }
}
