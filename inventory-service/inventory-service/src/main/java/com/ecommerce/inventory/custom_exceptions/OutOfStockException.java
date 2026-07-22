package com.ecommerce.inventory.custom_exceptions;

public class OutOfStockException extends RuntimeException {
	public OutOfStockException(String mesg) {
		super(mesg);
	}
}
