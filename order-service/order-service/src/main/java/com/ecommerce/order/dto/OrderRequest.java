package com.ecommerce.order.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderRequest {
	 @NotNull(message = "Customer Id is required")
	    private Long customerId;

	    @NotEmpty(message = "At least one item is required")
	    @Valid
	    private List<OrderItemRequest> items;
}