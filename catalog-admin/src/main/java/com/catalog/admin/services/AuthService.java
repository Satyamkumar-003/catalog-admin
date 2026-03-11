package com.catalog.admin.services;

import com.catalog.admin.common.AppException;
import com.catalog.admin.common.Constants;
import com.catalog.admin.config.JwtConfig;
import com.catalog.admin.dao.RoleDao;
import com.catalog.admin.dao.UserDao;
import com.catalog.admin.dto.LoginRequest;
import com.catalog.admin.dto.LoginResponse;
import com.catalog.admin.model.User;
import com.catalog.admin.utils.PasswordUtils;
import com.catalog.admin.utils.ValidationUtils;
import io.vertx.core.Future;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserDao userDao;
    private final RoleDao roleDao;
    private final JwtConfig jwtConfig;

    public AuthService(UserDao userDao, RoleDao roleDao, JwtConfig jwtConfig) {
        this.userDao = userDao;
        this.roleDao = roleDao;
        this.jwtConfig = jwtConfig;
    }

    public Future<LoginResponse> login(LoginRequest request) {
        ValidationUtils.requireNonBlank(request.getUsername(), "username");
        ValidationUtils.requireNonBlank(request.getPassword(), "password");

        return userDao.findByUsername(request.getUsername())
                .compose(optUser -> {
                    if (optUser.isEmpty()) {
                        return Future.failedFuture(AppException.unauthorized("Invalid credentials"));
                    }

                    User user = optUser.get();

                    if (!user.isActive()) {
                        return Future.failedFuture(AppException.unauthorized("Account is disabled"));
                    }

                    if (!PasswordUtils.verify(request.getPassword(), user.getPasswordHash())) {
                        return Future.failedFuture(AppException.unauthorized("Invalid credentials"));
                    }

                    return roleDao.findRolesByUserId(user.getId())
                            .map(roles -> buildLoginResponse(user, roles));
                });
    }

    private LoginResponse buildLoginResponse(User user, List<String> roles) {
        String token = generateToken(user, roles);
        int expiresInMinutes = jwtConfig.getExpiresInMinutes();

        log.info("User '{}' authenticated successfully", user.getUsername());

        return LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(expiresInMinutes * 60L)
                .username(user.getUsername())
                .roles(roles)
                .build();
    }

    private String generateToken(User user, List<String> roles) {
        JsonObject claims = new JsonObject()
                .put(Constants.CLAIM_USER_ID, user.getId())
                .put(Constants.CLAIM_USERNAME, user.getUsername())
                .put(Constants.CLAIM_ROLES, new JsonArray(roles));

        return jwtConfig.getJwtAuth().generateToken(claims, jwtConfig.getJwtOptions());
    }
}
