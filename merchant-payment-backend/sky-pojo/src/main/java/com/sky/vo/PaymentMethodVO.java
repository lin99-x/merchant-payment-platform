package com.sky.vo;

import com.sky.enumeration.PaymentMethodType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethodVO implements Serializable {

    private UUID id;

    private UUID customerId;

    private PaymentMethodType type;

    private String provider;

    private String last4;

    private Integer expiryMonth;

    private Integer expiryYear;

    private Boolean isDefault;

    private OffsetDateTime createdAt;
}