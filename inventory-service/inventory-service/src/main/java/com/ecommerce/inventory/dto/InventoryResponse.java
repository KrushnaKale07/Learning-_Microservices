package com.ecommerce.inventory.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InventoryResponse {
    private String skuCode;
    private String productName;
    private boolean inStock;
    private Integer availableQuantity;
    private Double price;
}
