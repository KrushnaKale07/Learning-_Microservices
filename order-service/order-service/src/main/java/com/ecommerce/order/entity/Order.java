package com.ecommerce.order.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order extends BaseEntity{
    

    @Column(nullable = false, unique = true)
    private String orderNumber;

    // Will come from Customer MS later
    @Column(nullable = false)
    private Long customerId;

    //  customer name at the time of placing the order
    @Column(nullable = false)
    private String customerName;

    @Column(nullable = false)
    private Double grandTotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PENDING;    

    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<OrderLine> orderLines = new ArrayList<>();

    //helper method
	public void addOrderLine(OrderLine line) {
		this.orderLines.add(line);
		line.setOrder(this);
		
	}

}