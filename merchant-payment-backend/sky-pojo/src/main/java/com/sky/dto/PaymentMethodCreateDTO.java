package com.sky.dto;

import com.sky.enumeration.PaymentMethodType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
public class PaymentMethodCreateDTO implements Serializable {

    @NotNull(message = "Payment method type is required")
    private PaymentMethodType type;

    @NotBlank(message = "Provider is required")
    private String provider;

    @NotBlank(message = "Token is required")
    private String token;

    private String last4;

    private Integer expiryMonth;

    private Integer expiryYear;

    private Boolean isDefault;
}