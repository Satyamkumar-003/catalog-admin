package com.catalog.admin.common;

public final class Constants {

    private Constants() {
    }

    public static final String API_PREFIX = "/api/v1";
    public static final String CONTENT_TYPE_JSON = "application/json";

    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";

    public static final String CLAIM_USER_ID = "userId";
    public static final String CLAIM_USERNAME = "username";
    public static final String CLAIM_ROLES = "roles";

    public static final String CTX_USER_ID = "userId";
    public static final String CTX_USERNAME = "username";
    public static final String CTX_ROLES = "roles";
}
