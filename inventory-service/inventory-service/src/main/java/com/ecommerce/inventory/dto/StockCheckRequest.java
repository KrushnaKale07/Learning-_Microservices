package com.ecommerce.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StockCheckRequest {
	@NotBlank(message = "SKU Code is required")
	private String skuCode;
	@NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than zero")
	private Integer quantity;
}
