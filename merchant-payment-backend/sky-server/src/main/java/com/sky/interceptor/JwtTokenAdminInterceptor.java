package com.sky.interceptor;

import com.sky.constant.JwtClaimsConstant;
import com.sky.context.BaseContext;
import com.sky.properties.JwtProperties;
import com.sky.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Interceptor for validating JWT tokens
 */
@Component
@Slf4j
public class JwtTokenAdminInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtProperties jwtProperties;

    /**
     * Validate JWT token before handling the request
     *
     * @param request
     * @param response
     * @param handler
     * @return
     * @throws Exception
     */
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // If the current intercepted handler is not a dynamic method, allow it to pass directly
        if (!(handler instanceof HandlerMethod)) {
            // Allow non-method handlers (e.g., static resources) to pass through
            return true;
        }

        //1. Get the token from the request header
        String token = request.getHeader(jwtProperties.getAdminTokenName());

        //2. Validate the token
        try {
            log.info("Validating JWT token: {}", token);
            Claims claims = JwtUtil.parseJWT(jwtProperties.getAdminSecretKey(), token);

            UUID userId = UUID.fromString(claims.get(JwtClaimsConstant.USER_ID).toString());
            UUID merchantId = UUID.fromString(claims.get(JwtClaimsConstant.MERCHANT_ID).toString());

            log.info("Current merchant user ID: {}", userId);
            log.info("Current merchant ID: {}", merchantId);

            BaseContext.setCurrentId(userId);
            BaseContext.setCurrentMerchantId(merchantId);

            //3. If valid, allow the request to proceed
            return true;
        } catch (Exception ex) {
            //4. If invalid, return 401 Unauthorized
            response.setStatus(401);
            return false;
        }
    }
}
