package com.gmadhu.foodies_backend.entity;

import com.gmadhu.foodies_backend.dto.OrderItem;
import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "orders")
public class OrderEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String userId;
    private String userAddress;
    private String phoneNumber;
    private String email;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_items")
    private List<OrderItem> orderedItems;

    private double amount;
    private String paymentStatus;
    private String razorpayOrderId;
    private String razorpaySignature;
    private String razorpayPaymentId;
    private String orderStatus;
}