# Rule 10: Data Security & Encryption

## Detection Patterns
```bash
grep -r "DatabaseEncryption\|encryptDbData\|decryptDbData\|ENCRYPTION_KEY\|ENCRYPTION_ALGORITHM" --include="*.java"
grep -r "@Lob.*binaryValue\|PropertyFlags.VALUE_ENCRYPTED" --include="*.java"
grep -r "databaseEncryptionKey\|createDbCiphers" --include="*.{java,xml,properties}"
```

## Transformations

### 1. Encryption Infrastructure - No Changes Required
**Pattern**: Preserve existing `DatabaseEncryption` class and encryption mechanisms intact
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/logic/dbenc/DatabaseEncryption.java`
**AFTER**:
```java
public class DatabaseEncryption {
    public static final String ENCRYPTION_ALGORITHM = "AES";
    public static final String ENCRYPTION_CRYPTOMODE = "CBC";
    public static final String ENCRYPTION_PADDING = "PKCS5PADDING";
    public static final byte[] ENCRYPTION_ALGORITHM_IV = { (byte) 0x00, (byte) 0x01, /* ... */ };

    // Encryption key distributed across multiple classes for security
    private static final String CODE_KEY_PART3 = "61737465724B6579";
    public static final byte[] ENCRYPTION_KEY = ByteUtils.hexStringToByteArray(
        KernelCVCertificateLogic.getPart1() +
        X509CertificateLogic.getPart2() +
        CODE_KEY_PART3 +
        LicenceManagementLogic.getPart4()
    );

    // Keep existing cipher initialization and encrypt/decrypt methods unchanged
    public static byte[] encryptDbData(byte[] data) throws DatabaseDecryptionException {
        synchronized (dataEncryptionCipher) {
            return dataEncryptionCipher.doFinal(data);
        }
    }

    public static byte[] decryptDbData(byte[] data) throws DatabaseDecryptionException {
        synchronized (dataDecryptionCipher) {
            return dataDecryptionCipher.doFinal(data);
        }
    }
}
```

### 2. Column-Based Encryption Entities - Preserve JPA Mappings
**Pattern**: Keep `@Lob` byte array columns and encryption flag logic intact
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/entity/KernelUserProperty.java:84-90,179-184`
**AFTER**:
```java
@Entity
@Table(name = "kernel_user_property")
public class KernelUserProperty extends KernelTenantBase implements KernelProperty {

    @Lob
    public byte[] getBinaryValue() {
        return this.binaryValue;
    }

    public void setBinaryValue(byte[] binaryValue) {
        this.binaryValue = binaryValue;
    }

    @Override
    @Transient
    public byte[] getDecryptedBinaryValue() {
        if ((flags & PropertyFlags.VALUE_ENCRYPTED.getKey()) == PropertyFlags.VALUE_ENCRYPTED.getKey()) {
            return decryptedBinaryValue;  // Use cached decrypted value
        } else {
            return binaryValue;  // Return unencrypted value directly
        }
    }
}
```

### 3. Salt-Based Encryption - Maintain Backward Compatibility
**Pattern**: Keep `SaltEncryption` utility using same key and IV
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/logic/util/SaltEncryption.java:31,84-95`
**AFTER**:
```java
public class SaltEncryption {
    private static final AlgorithmParameterSpec spec =
        new IvParameterSpec(DatabaseEncryption.ENCRYPTION_ALGORITHM_IV);
    private static final int SALT_SIZE = 20;

    private static byte[] encryptData(final byte[] data) throws LogicLayerInternalErrorException {
        Cipher encryptionCipher = createCipher();
        encryptionCipher.init(
            Cipher.ENCRYPT_MODE,
            new SecretKeySpec(DatabaseEncryption.ENCRYPTION_KEY, DatabaseEncryption.ENCRYPTION_ALGORITHM),
            spec
        );
        return encryptionCipher.doFinal(data);
    }

    // Same IV and key ensures existing encrypted data remains decryptable
}
```

### 4. Encryption Key Initialization - Verify Key Loading
**Pattern**: Database encryption key loaded from config.xml, decrypted with code key
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/logic/dbenc/DatabaseEncryption.java:96-115`
**AFTER**:
```java
public static void createDbCiphers(LocalConfig localConfig) throws DatabaseDecryptionException {
    String databaseEncryptionKey = localConfig.getDatabase().getDatabaseEncryptionKey();
    if (databaseEncryptionKey == null || databaseEncryptionKey.trim().isEmpty()) {
        throw new DatabaseDecryptionException("No Database Encryption key found in config.xml");
    }

    byte[] encryptedDbKey = Base64.decode(databaseEncryptionKey);
    DatabaseEncryption.createDbCiphers(encryptedDbKey);

    // Decrypts DB key using static ENCRYPTION_KEY (code key)
    // Initializes dataEncryptionCipher and dataDecryptionCipher
    // No key regeneration - existing keys must work
}
```

### 5. Test Encryption Backward Compatibility
**Pattern**: Verify existing encrypted data can be decrypted post-migration
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/utilities/tests/DatabaseEncryptionTest.java:46-53`
**AFTER**:
```java
@Test
public void encryptAndDecryptAesDeviceUniqueKeyWithValidKey()
    throws DatabaseDecryptionException, NoSuchAlgorithmException {

    // Create encryption key using existing mechanism
    byte[] encryptedDbKey = DatabaseEncryption.createNewEncryptedDbKey();
    byte[] deviceUniqueKey = create256BitAESKey().getEncoded();

    // Initialize ciphers with existing key
    DatabaseEncryption.createDbCiphers(encryptedDbKey);

    // Test round-trip encryption/decryption
    byte[] encryptedDeviceUniqueKey = DatabaseEncryption.encryptDbData(deviceUniqueKey);
    byte[] decryptedDeviceUniqueKey = DatabaseEncryption.decryptDbData(encryptedDeviceUniqueKey);

    assertArrayEquals(deviceUniqueKey, decryptedDeviceUniqueKey,
        "encryption/decryption AES does not deliver same result");
}
```

## Documentation
- Java Cryptography: https://docs.oracle.com/javase/8/docs/technotes/guides/security/crypto/CryptoSpec.html
- JPA Attribute Converters: https://thorben-janssen.com/how-to-use-jpa-type-converter-to/
- Database Column Encryption: https://sultanov.dev/blog/database-column-level-encryption-with-spring-data-jpa/

## Actions
1. Verify `DatabaseEncryption` class remains unchanged in migration
2. Confirm `ENCRYPTION_KEY` parts from multiple classes are preserved
3. Validate `databaseEncryptionKey` in config.xml is not modified
4. Test decryption of existing encrypted columns (user properties, group properties)
5. Run `DatabaseEncryptionTest` suite to verify backward compatibility
6. Ensure no key regeneration occurs during migration
7. Validate `@Lob` byte array mappings remain intact
8. Confirm PropertyFlags.VALUE_ENCRYPTED logic unchanged
9. Test SaltEncryption with existing encrypted data
10. Document that encryption keys are distributed security mechanism (DO NOT consolidate)
