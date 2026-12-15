package com.learneo.payment.controller;

import com.learneo.common.dto.ApiResponse;
import com.learneo.payment.dto.PaymentDetailResponse;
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

import java.util.Map;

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

    @PostMapping("/{id}/submit-utr")
    public ResponseEntity<ApiResponse<PaymentResponse>> submitUtr(
            Authentication authentication,
            @PathVariable("id") Long id,
            @RequestBody Map<String, String> body) {
        Long userId = currentUserId(authentication);
        String utr = body.get("utr");
        PaymentResponse response = paymentService.submitUtr(userId, id, utr);
        return ResponseEntity.ok(ApiResponse.success("UTR submitted successfully", response));
    }

    @PostMapping("/{id}/verify")
    public ResponseEntity<ApiResponse<PaymentResponse>> verifyPayment(
            Authentication authentication,
            @PathVariable("id") Long id) {
        Long userId = currentUserId(authentication);
        PaymentResponse response = paymentService.verifyPayment(userId, id);
        return ResponseEntity.ok(ApiResponse.success("Payment verified successfully", response));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<PaymentResponse>> rejectPayment(
            Authentication authentication,
            @PathVariable("id") Long id,
            @RequestBody Map<String, String> body) {
        Long userId = currentUserId(authentication);
        String reason = body.get("reason");
        PaymentResponse response = paymentService.rejectPayment(userId, id, reason);
        return ResponseEntity.ok(ApiResponse.success("Payment rejected successfully", response));
    }

    @PostMapping("/tutor/details")
    public ResponseEntity<ApiResponse<PaymentDetailResponse>> saveTutorPaymentDetails(
            Authentication authentication,
            @RequestBody Map<String, String> body) {
        Long userId = currentUserId(authentication);
        String accountHolderName = body.get("accountHolderName");
        String upiId = body.get("upiId");
        String qrCodeUrl = body.get("qrCodeUrl");

        PaymentDetailResponse response = paymentService.saveTutorPaymentDetails(
                userId, accountHolderName, upiId, qrCodeUrl);
        return ResponseEntity.ok(ApiResponse.success("Tutor payment details saved", response));
    }

    @GetMapping("/tutor/{tutorId}/details")
    public ResponseEntity<ApiResponse<PaymentDetailResponse>> getTutorPaymentDetails(
            @PathVariable("tutorId") Long tutorId) {
        PaymentDetailResponse response = paymentService.getTutorPaymentDetails(tutorId);
        return ResponseEntity.ok(ApiResponse.success("Tutor payment details fetched", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(
            Authentication authentication,
            @PathVariable("id") Long id) {
        Long userId = currentUserId(authentication);
        PaymentResponse response = paymentService.getPaymentById(userId, id);
        return ResponseEntity.ok(ApiResponse.success("Payment fetched successfully", response));
    }

    @GetMapping("/by-negotiation/{negotiationId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByNegotiation(
            Authentication authentication,
            @PathVariable("negotiationId") Long negotiationId) {
        Long userId = currentUserId(authentication);
        PaymentResponse response = paymentService.getPaymentByNegotiationId(userId, negotiationId);
        return ResponseEntity.ok(ApiResponse.success("Payment fetched successfully", response));
    }

    private Long currentUserId(Authentication authentication) {
        User user = userService.findEntityByEmail(authentication.getName());
        return user.getId();
    }

}
