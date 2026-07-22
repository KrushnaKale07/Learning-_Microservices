package com.ecommerce.order.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.http.HttpEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.order.custom_exceptions.OutOfStockException;
import com.ecommerce.order.custom_exceptions.ResourceNotFoundException;
import com.ecommerce.order.dto.InventoryResponse;
import com.ecommerce.order.dto.OrderItemRequest;
import com.ecommerce.order.dto.OrderRequest;
import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.entity.OrderLine;
import com.ecommerce.order.entity.OrderStatus;
import com.ecommerce.order.repository.OrderRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
	private final OrderRepository orderRepository;
	private final ModelMapper mapper;
	

	@Transactional
	public OrderResponse placeOrder(OrderRequest request) {
		/*
		 * 1. Check inventory for all the sku(Stock Keeping Unit) codes
		 */
		Map<String, InventoryResponse> inventoryMap = checkInventory(request);

		Order order = buildOrder(request, inventoryMap);

		deductStock(request.getItems());

		orderRepository.save(order);

		return mapper.map(order, OrderResponse.class);
	}

	private Order buildOrder(OrderRequest request, Map<String, InventoryResponse> inventoryMap) {
		/*
		 * 1. Create Order instance
		 * 2. Use UUID to generate unique order number & assign it
		 * 3. Set customer id.
		 */
		Order order = new Order();
		// UUID based random unique number
		String orderNumber = "Ord-" + UUID.randomUUID().toString();
		order.setOrderNumber(orderNumber);
		order.setCustomerId(request.getCustomerId());

		/* Temporary 
		 * 4. 
		 * - Hard coding the customer name
		 * - later will be fetched from Customer MS
		 * 5. Assign Order status
		 * 
		 */
		order.setCustomerName("Rama Patil");
		order.setStatus(OrderStatus.CONFIRMED);
		/*
		 * 6. Create OrderLine 
		 * 7.  add it to Order instance (Establish bi dir association)
		 * 
		 */
		double grandTotal = 0.0;
		for (OrderItemRequest requestItem : request.getItems()) {
			InventoryResponse inventory = inventoryMap.get(requestItem.getSkuCode());
			OrderLine line = new OrderLine();
			line.setSkuCode(requestItem.getSkuCode());

			line.setProductName(inventory.getProductName());

			line.setQuantity(requestItem.getQuantity());

			line.setUnitPrice(inventory.getPrice());

			line.setLineTotal(inventory.getPrice() * requestItem.getQuantity());

			grandTotal += line.getLineTotal();

			order.addOrderLine(line);
		}
		order.setGrandTotal(grandTotal);
		return order;
	}

	private void deductStock(List<OrderItemRequest> stockDeduct) {

		/* Make MS call to Inventory
		 *  - to deduct bulk stocks
		 *  RestTemplate Method
		 *  public <T> ResponseEntity<T> exchange(String url,HttpMethod method, 						   			HttpEntity<?> requestEntity,ParameterizedTypeReference<T>	responseType,
		  Object... uriVariables) throws RestClientException 

		 * HttpEntity - List<OrderItemRequest>
		 * Method - PUT
		 * ParameterizedTypeReference<ApiResponse>
		 */
		
		

		log.info("****Stock deduction status {}","Add Api Resp here....");

	}

	private Map<String, InventoryResponse> checkInventory(OrderRequest request) {
	
		/* 1. OrderRequest DTO (from client)
		 *  -  customerId
		 *  -  List<OrderItemRequest>  
		 *   - skuCode & quantity
		 * 2. Make a call to Inventory MS to check stock in entire order
		 *  -  for multiple sku codes of order items
		 *  
		 *  2.1 Create o.s.HttpEntity<T> instance
		 *    public HttpEntity(T body) 
		 *    T - request body - OrderItemRequest
		 * 
		 */

		HttpEntity<List<OrderItemRequest>> entity = 
				new HttpEntity<>(request.getItems());
		/*
		 * 2.2 Make InterService Call using RestTemplate Method
		 * public <T> ResponseEntity<T> exchange(String url, 
		 * HttpMethod method, 						   			HttpEntity<?> requestEntity,
		 * ParameterizedTypeReference<T>	responseType,
		 *  Object... uriVariables) throws RestClientException 
		 *  - Executes the HTTP method to the given URI template, 
		 *  Writes the given request entity to the request. 
		 *  Returns the response as ResponseEntity. 
		 *  ParameterizedTypeReference is used to pass generic type information.
		 *  Eg. Anonymous inner class - using abstract super class
		 *  new ParameterizedTypeReference<List<InventoryResponse>>() {}
		 */

		
		/*
		 * 2.3 Get Body of the ResponseEntity 
		 * T getBody()
		 */
		List<InventoryResponse> inventoryResponses =null;
		/* 2.4
		 * Iterate over the list of InventoryResponse
		 * In case of Inventory Item - not found 
		 *  - throw exception
		 *  In case of Inventory Item - not in stock
		 *  - throw exception
		 *  Important Design Rule - Inventory MS should not throw any exceptions 
		 *   - in case of Business Logic failure.
		 */
		inventoryResponses.forEach(item -> {
			if (item.getSkuCode().equals("SKU not found"))
				throw new ResourceNotFoundException(item.getSkuCode() + " not found !!!");
			if (!item.isInStock())
				throw new OutOfStockException(item.getSkuCode() + " is out of stock");
		});
		/*
		 * 2.5 
		 * Convert List -> Map & return.
		 */
		Map<String, InventoryResponse> inventoryMap = inventoryResponses.stream()
				.collect(Collectors.toMap(resp -> resp.getSkuCode(), resp -> resp));

		return inventoryMap;
	}

	public List<OrderResponse> getAllOrders() {
		return orderRepository.findAll().stream().map(order -> mapper.map(order, OrderResponse.class)).toList();
	}

	public OrderResponse getOrderById(Long id) {

		Order order = orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Order not found: " + id));
		return mapper.map(order, OrderResponse.class);
	}
}
