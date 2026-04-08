package com.sky.context;

import java.util.UUID;

public class BaseContext {

    public static ThreadLocal<UUID> userIdLocal = new ThreadLocal<>();
    public static ThreadLocal<UUID> merchantIdLocal = new ThreadLocal<>();

    public static void setCurrentId(UUID id) {
        userIdLocal.set(id);
    }

    public static UUID getCurrentId() {
        return userIdLocal.get();
    }

    public static void setCurrentMerchantId(UUID merchantId) {
        merchantIdLocal.set(merchantId);
    }

    public static UUID getCurrentMerchantId() {
        return merchantIdLocal.get();
    }

    public static void removeCurrentId() {
        userIdLocal.remove();
        merchantIdLocal.remove();
    }

}
