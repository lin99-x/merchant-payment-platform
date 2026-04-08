package com.sky.controller.user;

import com.sky.dto.CustomerLoginDTO;
import com.sky.dto.CustomerRegisterDTO;
import com.sky.result.Result;
import com.sky.service.CustomerService;
import com.sky.vo.CustomerVO;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@Slf4j
public class CustomerAuthController {

    @Autowired
    private CustomerService customerService;

    @PostMapping("/register")
    @Operation(summary = "Register a new customer")
    public Result<CustomerVO> register(@Valid @RequestBody CustomerRegisterDTO dto) {
        log.info("Customer registering: {}", dto.getEmail());
        CustomerVO customerVO = customerService.register(dto);
        return Result.success(customerVO);
    }

    @PostMapping("/login")
    @Operation(summary = "Login with password")
    public Result<CustomerVO> login(@Valid @RequestBody CustomerLoginDTO dto) {
        log.info("Customer logging in: {}", dto.getEmail());
        CustomerVO customerVO = customerService.loginByPassword(dto.getEmail(), dto.getPassword(), dto.getMerchantId());
        return Result.success(customerVO);
    }

    @GetMapping("/me")
    @Operation(summary = "Get current customer")
    public Result<CustomerVO> getCurrentCustomer() {
        UUID customerId = com.sky.context.CustomerContext.getCurrentCustomerId();
        CustomerVO customerVO = customerService.getCurrentCustomer(customerId);
        return Result.success(customerVO);
    }

    @PutMapping("/me")
    @Operation(summary = "Update current customer")
    public Result<CustomerVO> updateCurrentCustomer(@Valid @RequestBody CustomerRegisterDTO dto) {
        UUID customerId = com.sky.context.CustomerContext.getCurrentCustomerId();
        CustomerVO customerVO = customerService.updateCustomer(customerId, dto);
        return Result.success(customerVO);
    }

    @PostMapping("/regenerate-key")
    @Operation(summary = "Regenerate API key")
    public Result<CustomerVO> regenerateApiKey() {
        UUID customerId = com.sky.context.CustomerContext.getCurrentCustomerId();
        customerService.regenerateApiKey(customerId);
        CustomerVO customerVO = customerService.getCurrentCustomer(customerId);
        return Result.success(customerVO);
    }
}