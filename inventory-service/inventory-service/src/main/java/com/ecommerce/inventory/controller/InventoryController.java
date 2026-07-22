package com.ecommerce.inventory.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.inventory.dto.StockCheckRequest;
import com.ecommerce.inventory.service.InventoryServiceImpl;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryServiceImpl inventoryService;

     /**
     * POST /inventory/check-bulk
     * Body: [{"SKU-001",10} , {"SKU-002",40}, {"SKU-003",12}]
     *
     * Bulk find stocks of order items — more efficient for multi-item orders.
     */
    @PostMapping("/check-bulk")
    public ResponseEntity<?> findStockBulk(
            @RequestBody List<StockCheckRequest> request) {

        return ResponseEntity.ok(inventoryService.checkStockBulk(request));
    }

    /**
     * PUT /inventory/deduct
	    Payload - 
	    Body: [{"SKU-001",10} , {"SKU-002",40}, {"SKU-003",12}]
     *
     * Reduce stock after order is confirmed.
     * Called by Order Service after a successful order placement.
     */

    @PutMapping("/deduct-bulk")
    public ResponseEntity<?> deductStock(
            @RequestBody List<StockCheckRequest> request) {
        
        return ResponseEntity.ok(inventoryService.deductStockBulk(request));
    }
}
