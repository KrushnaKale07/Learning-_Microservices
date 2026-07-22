package com.ecommerce.inventory.service;

import java.util.List;

import com.ecommerce.inventory.dto.ApiResponse;
import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.dto.StockCheckRequest;

public interface InventoryService {

	List<InventoryResponse> checkStockBulk(List<StockCheckRequest> request);

	ApiResponse deductStockBulk(List<StockCheckRequest> request);

}
