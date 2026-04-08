package com.sky.vo;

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
public class CustomerVO implements Serializable {

    private UUID id;

    private UUID merchantId;

    private String email;

    private String phone;

    private String name;

    private String apiKey;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;
}