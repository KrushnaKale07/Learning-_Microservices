package com.ecommerce.order.dto;

import com.ecommerce.order.entity.OrderStatus;

import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class OrderResponse {
	private String orderNumber; // Human-readable reference like "ORD-1234"
//	private String skuCode;
//	private String productName;
	private String customerName;
//	private Integer quantity;	
	private OrderStatus status;
	private Double grandTotal;
}
