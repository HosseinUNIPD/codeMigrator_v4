package org.example.entities;

import jakarta.inject.Inject;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.IdGeneratorType;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.generator.BeforeExecutionGenerator;
import org.hibernate.generator.EventType;
import org.hibernate.generator.EventTypeSets;

import java.io.Serial;
import java.io.Serializable;
import java.lang.annotation.*;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.EnumSet;
import java.util.Random;

@Entity
@Table(name = "kernel_user")
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE, region = "kernelUserEntity-cache")
public class KernelUser extends KernelTenantBase implements Serializable {

    @Serial
    private static final long serialVersionUID = 8094902291494406142L;
    
    @Inject
    Logger logger;
    public static final String QUERY_REGION_GET_KERNEL_USER_BY_LOGINID = "query.KernelUser.GetUserByLoginId";
    private String ksUid;

    @Setter
    @Getter
    private String userLoginId;

    @Setter
    private long jpaVersion;

    @Id
    @GeneratedKsUidValue
    @Column(name = "ks_uid")
    public String getUid() {
        return this.ksUid;
    }

    public String getUserLoginId() {
        return this.userLoginId;
    }

    public void setUid(String ksUid) {
        this.ksUid = ksUid;
    }

    public void setUserLoginId(String userLoginId) {
        this.userLoginId = userLoginId;
    }

    @Version
    public long getJpaVersion() {
        return this.jpaVersion;
    }

    @Override
    public String toString() {
        return String.format("KernelUser [ksUid='%s', userLoginId='%s', tenantId='%s', jpaVersion='%s'",
                getUid(), getUserLoginId(), getKsTid(), this.getJpaVersion());
    }

    @IdGeneratorType(KsUidGenerator.class)
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.FIELD, ElementType.METHOD})
    @Inherited
    public @interface GeneratedKsUidValue {
        boolean usePersistentCounter() default false;
    }

    public static class KsUidGenerator implements BeforeExecutionGenerator {
        Random random;

        // Add default constructor for Hibernate
        public KsUidGenerator() {
            try {
                random = SecureRandom.getInstance("SHA1PRNG");
            } catch (NoSuchAlgorithmException e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        public EnumSet<EventType> getEventTypes() {
            return EventTypeSets.INSERT_ONLY;
        }

        @Override
        public Object generate(SharedSessionContractImplementor session, Object owner, Object currentValue, EventType eventType) {
            return generateRandomAlphaNumericString(64);
        }

        public String generateRandomAlphaNumericString(int length) {
            StringBuilder buff = new StringBuilder();
            for (int i = 0; i < length; i++) {
                buff.append(ALPHA_NUMERIC_ALPHABET[random.nextInt(ALPHA_NUMERIC_ALPHABET.length)]);
            }
            return buff.toString();
        }

        private static final char[] ALPHA_NUMERIC_ALPHABET = {'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q',
                'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z', 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r',
                's', 't', 'u', 'v', 'w', 'x', 'y', 'z', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9'};
    }
}
