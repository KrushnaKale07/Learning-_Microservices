package com.ecommerce.inventory.exception_handler;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ecommerce.inventory.custom_exceptions.OutOfStockException;
import com.ecommerce.inventory.custom_exceptions.ResourceNotFoundException;
import com.ecommerce.inventory.dto.ApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {
	@ExceptionHandler(ResourceNotFoundException.class)
	    public ResponseEntity<?> handleNotFound(
	            ResourceNotFoundException ex) {
	
	        return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                .body(new ApiResponse(ex.getMessage(),"Failed"));
	    }
	
	    @ExceptionHandler(OutOfStockException.class)
	    public ResponseEntity<?> handleOutOfStockException(
	    		OutOfStockException ex) {
	
	        return ResponseEntity.status(HttpStatus.CONFLICT)
	                .body(new ApiResponse(ex.getMessage(),"Failed"));
	    }
	    
	    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
	    public ResponseEntity<?> handleObjectOptimisticLockingFailureException(
	    		ObjectOptimisticLockingFailureException ex) {
	
	        return ResponseEntity.status(HttpStatus.CONFLICT)
	                .body(new ApiResponse(ex.getMessage(),"Failed"));
	    }
	    
	
}

