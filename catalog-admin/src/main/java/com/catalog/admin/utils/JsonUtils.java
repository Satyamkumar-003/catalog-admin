package com.catalog.admin.utils;

import io.vertx.core.json.JsonObject;

public final class JsonUtils {

    private JsonUtils() {
    }

    public static <T> T fromJson(JsonObject json, Class<T> clazz) {
        return json.mapTo(clazz);
    }

    public static JsonObject toJson(Object obj) {
        return JsonObject.mapFrom(obj);
    }
}
