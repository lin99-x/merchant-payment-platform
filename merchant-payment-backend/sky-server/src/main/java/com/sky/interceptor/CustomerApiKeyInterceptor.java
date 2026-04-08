package com.sky.interceptor;

import com.sky.context.CustomerContext;
import com.sky.entity.Customer;
import com.sky.mapper.CustomerMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@Slf4j
public class CustomerApiKeyInterceptor implements HandlerInterceptor {

    @Autowired
    private CustomerMapper customerMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // Skip if not a Spring MVC handler (e.g., static resources)
        if (!(handler instanceof org.springframework.web.method.HandlerMethod)) {
            return true;
        }

        // Get API key from header
        String apiKey = request.getHeader("X-API-Key");
        
        // If no API key, skip (let the endpoint handle authentication)
        if (apiKey == null || apiKey.isBlank()) {
            return true;
        }

        // Validate API key
        try {
            Customer customer = customerMapper.selectByApiKey(apiKey);
            if (customer != null) {
                CustomerContext.setCurrentCustomerId(customer.getId());
                log.debug("Customer authenticated via API key: {}", customer.getId());
            } else {
                log.warn("Invalid API key attempted: {}", apiKey);
            }
        } catch (Exception e) {
            log.error("Error validating customer API key: {}", e.getMessage());
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // Clear customer context after request
        CustomerContext.clear();
    }
}