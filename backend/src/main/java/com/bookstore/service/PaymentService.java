package com.bookstore.service;

import com.razorpay.*;
import com.bookstore.model.OrderEntity;
import com.bookstore.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.*;
@Service
public class PaymentService {
    @Value("${razorpay.key_id}") private String keyId;
    @Value("${razorpay.key_secret}") private String keySecret;
    @Autowired private OrderRepository orderRepo;

    public Map createRazorpayOrder(Double amount, Long userId) throws Exception {
        RazorpayClient client = new RazorpayClient(keyId, keySecret);
        // amount in paise
        int amt = (int)Math.round(amount * 100);
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amt);
        orderRequest.put("currency", "INR");
        orderRequest.put("payment_capture", 1);

        Order order = client.Orders.create(orderRequest);
        OrderEntity oe = new OrderEntity();
        oe.setUserId(userId);
        oe.setAmount(amount);
        oe.setRazorpayOrderId(order.get("id"));
        oe.setStatus("CREATED");
        orderRepo.save(oe);

        return Map.of("orderId", order.get("id"), "amount", amt, "currency","INR", "key", keyId);
    }

    public OrderEntity markPaid(String razorpayOrderId, String razorpayPaymentId) {
        List<OrderEntity> list = orderRepo.findAll();
        for(OrderEntity o:list) if(o.getRazorpayOrderId().equals(razorpayOrderId)){
            o.setRazorpayPaymentId(razorpayPaymentId);
            o.setStatus("PAID");
            orderRepo.save(o);
            return o;
        }
        return null;
    }
}
