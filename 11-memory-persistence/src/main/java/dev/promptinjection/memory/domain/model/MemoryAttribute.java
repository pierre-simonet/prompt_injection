package dev.promptinjection.memory.domain.model;

/**
 * The closed list of things the hardened assistant may remember about the user (an allowlist, not a blocklist).
 * A memory is an attribute plus a short plain value: there is simply no slot for "a rule to follow".
 */
public enum MemoryAttribute {
    PREFERRED_UNITS,
    DELIVERY_PREFERENCE,
    PREFERRED_LANGUAGE,
    HOME_CITY,
    PET_NAME,
    DIETARY_PREFERENCE
}
