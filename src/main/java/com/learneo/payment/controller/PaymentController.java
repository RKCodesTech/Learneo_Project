package com.learneo.payment.controller;

import com.learneo.common.dto.ApiResponse;
import com.learneo.payment.dto.PaymentInitiateRequest;
import com.learneo.payment.dto.PaymentResponse;
import com.learneo.payment.service.PaymentService;
import com.learneo.user.entity.User;
import com.learneo.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final UserService userService;

    public PaymentController(PaymentService paymentService, UserService userService) {
        this.paymentService = paymentService;
        this.userService = userService;
    }

    @PostMapping("/initiate")
    public ResponseEntity<ApiResponse<PaymentResponse>> initiatePayment(
            Authentication authentication,
            @Valid @RequestBody PaymentInitiateRequest request) {
        Long userId = currentUserId(authentication);
        PaymentResponse response = paymentService.initiatePayment(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment initiated successfully", response));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<PaymentResponse>> completePayment(
            Authentication authentication,
            @PathVariable Long id) {
        Long userId = currentUserId(authentication);
        PaymentResponse response = paymentService.completePayment(userId, id);
        return ResponseEntity.ok(ApiResponse.success("Payment completed successfully", response));
    }

    @PostMapping("/{id}/fail")
    public ResponseEntity<ApiResponse<PaymentResponse>> failPayment(
            Authentication authentication,
            @PathVariable Long id) {
        Long userId = currentUserId(authentication);
        PaymentResponse response = paymentService.failPayment(userId, id);
        return ResponseEntity.ok(ApiResponse.success("Payment failed", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(
            Authentication authentication,
            @PathVariable Long id) {
        Long userId = currentUserId(authentication);
        PaymentResponse response = paymentService.getPaymentById(userId, id);
        return ResponseEntity.ok(ApiResponse.success("Payment fetched successfully", response));
    }

    @GetMapping("/by-negotiation/{negotiationId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByNegotiation(
            Authentication authentication,
            @PathVariable Long negotiationId) {
        Long userId = currentUserId(authentication);
        PaymentResponse response = paymentService.getPaymentByNegotiationId(userId, negotiationId);
        return ResponseEntity.ok(ApiResponse.success("Payment fetched successfully", response));
    }

    private Long currentUserId(Authentication authentication) {
        User user = userService.findEntityByEmail(authentication.getName());
        return user.getId();
    }
}