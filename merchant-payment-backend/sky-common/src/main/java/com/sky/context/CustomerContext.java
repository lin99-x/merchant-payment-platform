package com.sky.context;

import java.util.UUID;

public class CustomerContext {

    public static ThreadLocal<UUID> currentCustomerId = new ThreadLocal<>();

    public static void setCurrentCustomerId(UUID id) {
        currentCustomerId.set(id);
    }

    public static UUID getCurrentCustomerId() {
        return currentCustomerId.get();
    }

    public static void clear() {
        currentCustomerId.remove();
    }
}