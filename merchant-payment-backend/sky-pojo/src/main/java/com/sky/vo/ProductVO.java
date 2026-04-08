package com.sky.vo;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "Product response")
public class ProductVO implements Serializable {

    @Schema(description = "Product ID")
    private UUID id;

    @Schema(description = "Merchant ID")
    private UUID merchantId;

    @Schema(description = "Product name")
    private String name;

    @Schema(description = "Product description")
    private String description;

    @Schema(description = "Product price in smallest currency unit")
    private Long price;

    @Schema(description = "ISO 4217 currency code")
    private String currency;

    @Schema(description = "Product image URL")
    private String imageUrl;

    @Schema(description = "Creation time")
    private OffsetDateTime createdAt;

    @Schema(description = "Last update time")
    private OffsetDateTime updatedAt;

}
