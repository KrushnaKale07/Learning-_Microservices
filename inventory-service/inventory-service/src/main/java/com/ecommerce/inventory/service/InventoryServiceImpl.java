package com.ecommerce.inventory.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.inventory.custom_exceptions.OutOfStockException;
import com.ecommerce.inventory.custom_exceptions.ResourceNotFoundException;
import com.ecommerce.inventory.dto.ApiResponse;
import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.dto.StockCheckRequest;
import com.ecommerce.inventory.entity.InventoryItem;
import com.ecommerce.inventory.repository.InventoryRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl {

	private final InventoryRepository inventoryRepository;
	private final ModelMapper mapper;	

	/**
	 * Bulk stock check — more efficient when an order has multiple line items.
	 * Returns one InventoryResponse per SKU.
	 */

	public List<InventoryResponse> checkStockBulk(List<StockCheckRequest> stockCheckRequest) {

		log.info("Bulk stock check");
		/*
		 * StockCheckRequest 
		 *  - skuCode,quantity
		 * 1. Get List<String-skuCode> from List<StockCheckRequest>
		 */
		List<String> skuCodes = stockCheckRequest.stream()
				.map(StockCheckRequest::getSkuCode).toList();
		/*
		 * 2. Convert 
		 *  - List<StockCheckRequest>
		 *  to a Map<String - skuCode , Integer - quantity>
		 */
		Map<String, Integer> quantityMap = stockCheckRequest.stream()
				.collect(Collectors.toMap
						(StockCheckRequest::getSkuCode, 						StockCheckRequest::getQuantity)); 
		/*
		 * 3.
		 * Get the Map of InventoryItems by skuCodes from InventoryRepo
		 */

		Map<String, InventoryItem> inventoryMap = inventoryRepository.findBySkuCodeIn(skuCodes).stream()
				.collect(Collectors.toMap(
						InventoryItem::getSkuCode, 
						inventoryItem -> inventoryItem));
		/*
		 * 4. Create & return
		 *  - List<InventoryResponse>
		 *   - with inStock , skuCode set correctly
		 */

		return stockCheckRequest.stream().map(stockCheck -> {

			String skuCode = stockCheck.getSkuCode();
			InventoryItem item = inventoryMap.get(skuCode);
			InventoryResponse response = new InventoryResponse();
			if (item == null) {
				response.setSkuCode("SKU not found");

			} else {
				mapper.map(item, response);
			}

			Integer requestedQty = quantityMap.get(item.getSkuCode());
			response.setInStock(item.getAvailableQuantity() >= requestedQty);
			return response;
		}).toList();
	}

	/**
	 * Reduce stock when an order is confirmed. 
	 * In a real system this would be in a
	 * distributed transaction / saga.
	 */
	@Transactional
	public ApiResponse deductStockBulk(List<StockCheckRequest> requests) {

		/*
		 * Validate InventoryItem
		 *  - optional checks
		 *  Reduce available quantity
		 *  - return ApiResponse
		 */
		for (StockCheckRequest request : requests) {

			InventoryItem item = inventoryRepository.findBySkuCode(request.getSkuCode())
					.orElseThrow(() -> new ResourceNotFoundException(
							"Inventory Item with this sku code -" + request.getSkuCode() + " not found !!!!"));
			if (item.getAvailableQuantity() >= request.getQuantity()) {
				item.setAvailableQuantity(item.getAvailableQuantity() - request.getQuantity());
			} else {
				throw new OutOfStockException("Item out of stock !!!!");
			}
		}
		return new ApiResponse("Stock deducted !", "SUCCESS");
	}
}
