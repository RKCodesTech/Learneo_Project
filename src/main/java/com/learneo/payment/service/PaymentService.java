package com.learneo.payment.service;

import com.learneo.common.exception.BadRequestException;
import com.learneo.common.exception.ResourceNotFoundException;
import com.learneo.common.exception.UnauthorizedException;
import com.learneo.learningrequest.entity.LearningRequest;
import com.learneo.learningrequest.repository.LearningRequestRepository;
import com.learneo.negotiation.entity.Negotiation;
import com.learneo.negotiation.repository.NegotiationRepository;
import com.learneo.payment.dto.PaymentInitiateRequest;
import com.learneo.payment.dto.PaymentResponse;
import com.learneo.payment.entity.Payment;
import com.learneo.payment.repository.PaymentRepository;
import com.learneo.skill.entity.Skill;
import com.learneo.skill.repository.SkillRepository;
import com.learneo.user.entity.User;
import com.learneo.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final NegotiationRepository negotiationRepository;
    private final LearningRequestRepository learningRequestRepository;
    private final UserService userService;
    private final SkillRepository skillRepository;

    public PaymentService(PaymentRepository paymentRepository,
                          NegotiationRepository negotiationRepository,
                          LearningRequestRepository learningRequestRepository,
                          UserService userService,
                          SkillRepository skillRepository) {
        this.paymentRepository = paymentRepository;
        this.negotiationRepository = negotiationRepository;
        this.learningRequestRepository = learningRequestRepository;
        this.userService = userService;
        this.skillRepository = skillRepository;
    }

    @Transactional
    public PaymentResponse initiatePayment(Long currentUserId, PaymentInitiateRequest request) {
        Negotiation negotiation = negotiationRepository.findById(request.getNegotiationId())
                .orElseThrow(() -> new ResourceNotFoundException("Negotiation not found"));

        LearningRequest lr = learningRequestRepository.findById(negotiation.getLearningRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Learning request not found"));

        if (!lr.getRequesterId().equals(currentUserId)) {
            throw new UnauthorizedException("Only the requester can initiate payment");
        }

        if (!"AGREED".equals(negotiation.getStatus())) {
            throw new BadRequestException("Payment can only be initiated for AGREED negotiations");
        }

        if (negotiation.getAgreedPrice() == null) {
            throw new BadRequestException("Agreed price is missing");
        }

        if (paymentRepository.findByNegotiationId(negotiation.getId()).isPresent()) {
            throw new BadRequestException("Payment already exists for this negotiation");
        }

        Payment payment = new Payment();
        payment.setNegotiationId(negotiation.getId());
        payment.setPayerId(currentUserId);
        payment.setAmount(negotiation.getAgreedPrice());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setStatus("PENDING");
        payment.setTransactionReference("TXN-" + UUID.randomUUID().toString());

        Long id = paymentRepository.insert(payment);
        payment.setId(id);

        return toResponse(payment, lr);
    }

    @Transactional
    public PaymentResponse completePayment(Long currentUserId, Long paymentId) {
        return transitionPayment(currentUserId, paymentId, "COMPLETED");
    }

    @Transactional
    public PaymentResponse failPayment(Long currentUserId, Long paymentId) {
        return transitionPayment(currentUserId, paymentId, "FAILED");
    }

    private PaymentResponse transitionPayment(Long currentUserId, Long paymentId, String newStatus) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        if (!payment.getPayerId().equals(currentUserId)) {
            throw new UnauthorizedException("Only the payer can update payment status");
        }

        if (!"PENDING".equals(payment.getStatus())) {
            throw new BadRequestException("Only PENDING payments can be updated");
        }

        boolean updated = paymentRepository.updateStatus(paymentId, newStatus);
        if (!updated) {
            throw new BadRequestException("Payment is no longer PENDING");
        }

        payment.setStatus(newStatus);
        Negotiation negotiation = negotiationRepository.findById(payment.getNegotiationId()).orElseThrow();
        LearningRequest lr = learningRequestRepository.findById(negotiation.getLearningRequestId()).orElseThrow();

        return toResponse(payment, lr);
    }

    public PaymentResponse getPaymentById(Long currentUserId, Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        Negotiation negotiation = negotiationRepository.findById(payment.getNegotiationId()).orElseThrow();
        LearningRequest lr = learningRequestRepository.findById(negotiation.getLearningRequestId()).orElseThrow();

        validateParticipant(lr, currentUserId);
        return toResponse(payment, lr);
    }

    public PaymentResponse getPaymentByNegotiationId(Long currentUserId, Long negotiationId) {
        Payment payment = paymentRepository.findByNegotiationId(negotiationId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for this negotiation"));

        Negotiation negotiation = negotiationRepository.findById(negotiationId).orElseThrow();
        LearningRequest lr = learningRequestRepository.findById(negotiation.getLearningRequestId()).orElseThrow();

        validateParticipant(lr, currentUserId);
        return toResponse(payment, lr);
    }

    private void validateParticipant(LearningRequest lr, Long currentUserId) {
        if (!lr.getRequesterId().equals(currentUserId) && !lr.getTeacherId().equals(currentUserId)) {
            throw new UnauthorizedException("You are not a participant of this payment");
        }
    }

    private PaymentResponse toResponse(Payment payment, LearningRequest lr) {
        PaymentResponse res = new PaymentResponse();
        res.setId(payment.getId());
        res.setNegotiationId(payment.getNegotiationId());
        res.setPayerId(payment.getPayerId());
        res.setAmount(payment.getAmount());
        res.setPaymentMethod(payment.getPaymentMethod());
        res.setStatus(payment.getStatus());
        res.setTransactionReference(payment.getTransactionReference());
        res.setCreatedAt(payment.getCreatedAt());
        res.setUpdatedAt(payment.getUpdatedAt());

        User payer = userService.findEntityById(payment.getPayerId());
        User teacher = userService.findEntityById(lr.getTeacherId());
        Skill skill = skillRepository.findSkillById(lr.getSkillId())
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));

        res.setPayerName(payer.getName());
        res.setTeacherName(teacher.getName());
        res.setSkillName(skill.getName());

        return res;
    }
}