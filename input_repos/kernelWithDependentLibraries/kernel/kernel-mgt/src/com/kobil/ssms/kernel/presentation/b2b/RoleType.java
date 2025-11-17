package com.kobil.ssms.kernel.presentation.b2b;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * This enum class is used to identify type of Role. Re-maps the roleIds 1-4 to the corresponding role of the target
 * tenant (subtenant).
 *
 * @author Osman KAPLAN
 */
public enum RoleType {
    /**
     * While adding operator, want to assign "superAdmin" role then use `1`.
     */
    SUPER_ADMIN("SUPER_ADMIN",1),
    /**
     * While adding operator, want to assign "admin" role then use `2`.
     */
    ADMIN("ADMIN",2),
    /**
     * While adding operator, want to assign "helpDesk" role then use `3`.
     */
    HELPDESK("HELPDESK",3),
    /**
     * While adding operator, want to assign "reviewer" role then use `4`.
     */
    REVIEWER("REVIEWER",4);

    private final String name;
    private final Integer value;

    static final Map<Integer, RoleType> values = Arrays.stream(RoleType.values())
            .collect(Collectors.toMap(RoleType::getValue, Function.identity()));

    public Integer getValue() {
        return value;
    }

    public String getName() {
        return name;
    }

    RoleType(String name, Integer value) {
        this.name = name;
        this.value = value;
    }

    public static RoleType fromValue(final int value) {
        return values.get(value);
    }
}
