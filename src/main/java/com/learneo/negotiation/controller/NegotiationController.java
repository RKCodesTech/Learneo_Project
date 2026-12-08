package com.learneo.negotiation.controller;

import com.learneo.common.dto.ApiResponse;
import com.learneo.negotiation.dto.*;
import com.learneo.negotiation.service.NegotiationService;
import com.learneo.user.entity.User;
import com.learneo.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/negotiations")
public class NegotiationController {

    private final NegotiationService negotiationService;
    private final UserService userService;

    public NegotiationController(NegotiationService negotiationService, UserService userService) {
        this.negotiationService = negotiationService;
        this.userService = userService;
    }

    // ==================== Start Negotiation ====================

    @PostMapping
    public ResponseEntity<ApiResponse<NegotiationResponse>> startNegotiation(
            Authentication authentication,
            @Valid @RequestBody NegotiationStartRequest request) {

        Long currentUserId = currentUserId(authentication);
        NegotiationResponse response = negotiationService.startNegotiation(currentUserId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Negotiation started successfully", response));
    }

    // ==================== Make Offer ====================

    @PostMapping("/{id}/offers")
    public ResponseEntity<ApiResponse<NegotiationOfferResponse>> makeOffer(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody NegotiationOfferRequest request) {

        Long currentUserId = currentUserId(authentication);
        NegotiationOfferResponse response = negotiationService.makeOffer(currentUserId, id, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Offer submitted successfully", response));
    }

    // ==================== Accept Offer ====================

    @PostMapping("/{id}/accept")
    public ResponseEntity<ApiResponse<NegotiationResponse>> acceptOffer(
            Authentication authentication,
            @PathVariable Long id) {

        Long currentUserId = currentUserId(authentication);
        NegotiationResponse response = negotiationService.acceptOffer(currentUserId, id);

        return ResponseEntity.ok(
                ApiResponse.success("Offer accepted successfully", response));
    }

    // ==================== Cancel Negotiation ====================

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<NegotiationResponse>> cancelNegotiation(
            Authentication authentication,
            @PathVariable Long id) {

        Long currentUserId = currentUserId(authentication);
        NegotiationResponse response = negotiationService.cancelNegotiation(currentUserId, id);

        return ResponseEntity.ok(
                ApiResponse.success("Negotiation cancelled successfully", response));
    }

    // ==================== Get Negotiation ====================

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<NegotiationResponse>> getNegotiationById(
            Authentication authentication,
            @PathVariable Long id) {

        Long currentUserId = currentUserId(authentication);
        NegotiationResponse response = negotiationService.getNegotiationById(currentUserId, id);

        return ResponseEntity.ok(
                ApiResponse.success("Negotiation fetched successfully", response));
    }

    // ==================== Get All Offers ====================

    @GetMapping("/{id}/offers")
    public ResponseEntity<ApiResponse<List<NegotiationOfferResponse>>> getOffers(
            Authentication authentication,
            @PathVariable Long id) {

        Long currentUserId = currentUserId(authentication);
        List<NegotiationOfferResponse> offers = negotiationService.getOffers(currentUserId, id);

        return ResponseEntity.ok(
                ApiResponse.success("Offer history fetched successfully", offers));
    }

    // ==================== Helper ====================

    private Long currentUserId(Authentication authentication) {
        User user = userService.findEntityByEmail(authentication.getName());
        return user.getId();
    }
}