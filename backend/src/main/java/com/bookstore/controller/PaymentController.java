package com.bookstore.controller;

import com.bookstore.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/pay")
@CrossOrigin(origins="*")
public class PaymentController {
    @Autowired private PaymentService ps;

    @PostMapping("/create")
    public Map createOrder(@RequestBody Map body) throws Exception {
        Double amount = Double.parseDouble(body.get("amount").toString());
        Long userId = Long.parseLong(body.get("userId").toString());
        return ps.createRazorpayOrder(amount, userId);
    }

    @PostMapping("/verify")
    public Map verify(@RequestBody Map body) {
        // In production validate the signature using Razorpay SDK
        String orderId = (String)body.get("razorpay_order_id");
        String paymentId = (String)body.get("razorpay_payment_id");
        OrderEntity o = ps.markPaid(orderId,paymentId);
        if(o==null) return Map.of("ok",false);
        return Map.of("ok",true,"orderId", o.getId());
    }
}
