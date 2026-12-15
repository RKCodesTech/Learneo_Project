package com.learneo.payment.service;

import com.learneo.common.exception.BadRequestException;
import com.learneo.common.exception.ResourceNotFoundException;
import com.learneo.common.exception.UnauthorizedException;
import com.learneo.learningrequest.entity.LearningRequest;
import com.learneo.learningrequest.repository.LearningRequestRepository;
import com.learneo.negotiation.entity.Negotiation;
import com.learneo.negotiation.repository.NegotiationRepository;
import com.learneo.notification.service.NotificationService;
import com.learneo.payment.dto.PaymentDetailResponse;
import com.learneo.payment.dto.PaymentInitiateRequest;
import com.learneo.payment.dto.PaymentResponse;
import com.learneo.payment.entity.Payment;
import com.learneo.payment.entity.PaymentHistory;
import com.learneo.payment.entity.TutorPaymentDetail;
import com.learneo.payment.repository.PaymentHistoryRepository;
import com.learneo.payment.repository.PaymentRepository;
import com.learneo.payment.repository.TutorPaymentDetailRepository;
import com.learneo.skill.entity.Skill;
import com.learneo.skill.repository.SkillRepository;
import com.learneo.user.entity.User;
import com.learneo.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final TutorPaymentDetailRepository tutorPaymentDetailRepository;
    private final PaymentHistoryRepository paymentHistoryRepository;
    private final NegotiationRepository negotiationRepository;
    private final LearningRequestRepository learningRequestRepository;
    private final UserService userService;
    private final SkillRepository skillRepository;

    @Autowired(required = false)
    private NotificationService notificationService;

    public PaymentService(PaymentRepository paymentRepository,
                          TutorPaymentDetailRepository tutorPaymentDetailRepository,
                          PaymentHistoryRepository paymentHistoryRepository,
                          NegotiationRepository negotiationRepository,
                          LearningRequestRepository learningRequestRepository,
                          UserService userService,
                          SkillRepository skillRepository) {
        this.paymentRepository = paymentRepository;
        this.tutorPaymentDetailRepository = tutorPaymentDetailRepository;
        this.paymentHistoryRepository = paymentHistoryRepository;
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

        PaymentHistory history = new PaymentHistory();
        history.setPaymentId(id);
        history.setActionById(currentUserId);
        history.setActionType("INITIATED");
        history.setOldStatus("NONE");
        history.setNewStatus("PENDING");
        paymentHistoryRepository.insert(history);

        return toResponse(payment, lr);
    }

    @Transactional
    public PaymentResponse submitUtr(Long currentUserId, Long paymentId, String utr) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        if (!payment.getPayerId().equals(currentUserId)) {
            throw new UnauthorizedException("Only the payer can submit UTR");
        }

        if (!"PENDING".equals(payment.getStatus()) && !"REJECTED".equals(payment.getStatus())) {
            throw new BadRequestException("Payment is not in a state to accept UTR");
        }

        if (utr == null || utr.trim().isEmpty()) {
            throw new BadRequestException("UTR cannot be empty");
        }

        String cleanUtr = utr.trim();
        String previousStatus = payment.getStatus();

        boolean updated = paymentRepository.submitUtr(paymentId, cleanUtr);
        if (!updated) {
            throw new BadRequestException("Failed to submit UTR. Duplicate UTR or invalid state.");
        }

        PaymentHistory history = new PaymentHistory();
        history.setPaymentId(paymentId);
        history.setActionById(currentUserId);
        history.setActionType("UTR_SUBMITTED");
        history.setOldStatus(previousStatus);
        history.setNewStatus("PENDING_VERIFICATION");
        history.setNotes("UTR: " + cleanUtr);
        paymentHistoryRepository.insert(history);

        payment.setStatus("PENDING_VERIFICATION");
        payment.setUtrReference(cleanUtr);

        Negotiation negotiation = negotiationRepository.findById(payment.getNegotiationId()).orElseThrow();
        LearningRequest lr = learningRequestRepository.findById(negotiation.getLearningRequestId()).orElseThrow();

        String skillName = resolveSkillName(lr.getSkillId());
        String learnerName = userService.findEntityById(lr.getRequesterId()).getName();

        createNotificationSafe(
                lr.getTeacherId(),
                "PAYMENT_PENDING_VERIFICATION",
                learnerName + " submitted UTR " + cleanUtr + " for " + skillName + ".",
                negotiation.getId()
        );

        return toResponse(payment, lr);
    }

    @Transactional
    public PaymentResponse verifyPayment(Long currentUserId, Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        Negotiation negotiation = negotiationRepository.findById(payment.getNegotiationId())
                .orElseThrow(() -> new ResourceNotFoundException("Negotiation not found"));
        LearningRequest lr = learningRequestRepository.findById(negotiation.getLearningRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Learning request not found"));

        if (!lr.getTeacherId().equals(currentUserId)) {
            throw new UnauthorizedException("Only the tutor can verify this payment");
        }

        if (!"PENDING_VERIFICATION".equals(payment.getStatus())) {
            throw new BadRequestException("Payment is not pending verification");
        }

        boolean updated = paymentRepository.verifyPayment(paymentId);
        if (!updated) {
            throw new BadRequestException("Failed to verify payment. Concurrent update?");
        }

        PaymentHistory history = new PaymentHistory();
        history.setPaymentId(paymentId);
        history.setActionById(currentUserId);
        history.setActionType("VERIFIED");
        history.setOldStatus("PENDING_VERIFICATION");
        history.setNewStatus("COMPLETED");
        paymentHistoryRepository.insert(history);

        payment.setStatus("COMPLETED");
        payment.setVerifiedByTeacher(true);

        String skillName = resolveSkillName(lr.getSkillId());
        String tutorName = userService.findEntityById(lr.getTeacherId()).getName();
        String amountText = formatAmount(payment.getAmount());

        createNotificationSafe(
                lr.getRequesterId(),
                "PAYMENT_COMPLETED",
                tutorName + " verified your ₹" + amountText + " payment for " + skillName + ".",
                negotiation.getId()
        );

        return toResponse(payment, lr);
    }

    @Transactional
    public PaymentResponse rejectPayment(Long currentUserId, Long paymentId, String reason) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        Negotiation negotiation = negotiationRepository.findById(payment.getNegotiationId())
                .orElseThrow(() -> new ResourceNotFoundException("Negotiation not found"));
        LearningRequest lr = learningRequestRepository.findById(negotiation.getLearningRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Learning request not found"));

        if (!lr.getTeacherId().equals(currentUserId)) {
            throw new UnauthorizedException("Only the tutor can reject this payment");
        }

        if (!"PENDING_VERIFICATION".equals(payment.getStatus())) {
            throw new BadRequestException("Payment is not pending verification");
        }

        boolean updated = paymentRepository.rejectPayment(paymentId, reason);
        if (!updated) {
            throw new BadRequestException("Failed to reject payment.");
        }

        PaymentHistory history = new PaymentHistory();
        history.setPaymentId(paymentId);
        history.setActionById(currentUserId);
        history.setActionType("REJECTED");
        history.setOldStatus("PENDING_VERIFICATION");
        history.setNewStatus("REJECTED");
        history.setNotes(reason);
        paymentHistoryRepository.insert(history);

        payment.setStatus("REJECTED");
        payment.setRejectionReason(reason);

        String skillName = resolveSkillName(lr.getSkillId());
        String tutorName = userService.findEntityById(lr.getTeacherId()).getName();
        String reasonText = (reason != null && !reason.isBlank()) ? " — " + reason.trim() : ".";

        createNotificationSafe(
                lr.getRequesterId(),
                "PAYMENT_REJECTED",
                tutorName + " rejected your payment for " + skillName + reasonText,
                negotiation.getId()
        );

        return toResponse(payment, lr);
    }

    @Transactional
    public PaymentDetailResponse saveTutorPaymentDetails(Long userId,
                                                       String accountHolderName,
                                                       String upiId,
                                                       String qrCodeUrl) {
        User tutor = userService.findEntityById(userId);

        String cleanUpi = upiId != null ? upiId.trim() : "";
        String cleanQr = qrCodeUrl != null ? qrCodeUrl.trim() : "";
        String cleanHolder = (accountHolderName != null && !accountHolderName.trim().isEmpty())
                ? accountHolderName.trim()
                : tutor.getName();

        if (cleanUpi.isEmpty() && cleanQr.isEmpty()) {
            throw new BadRequestException("Please provide either a UPI ID or a QR scanner URL/image");
        }

        TutorPaymentDetail detail = new TutorPaymentDetail();
        detail.setUserId(userId);
        detail.setAccountHolderName(cleanHolder);
        detail.setUpiId(cleanUpi);
        detail.setQrCodeUrl(cleanQr);

        tutorPaymentDetailRepository.saveOrUpdate(detail);

        PaymentDetailResponse response = new PaymentDetailResponse();
        response.setUserId(tutor.getId());
        response.setName(tutor.getName());
        response.setAccountHolderName(cleanHolder);
        response.setUpiId(cleanUpi);
        response.setQrCodeUrl(cleanQr);
        return response;
    }

    public PaymentDetailResponse getTutorPaymentDetails(Long tutorId) {
        User tutor = userService.findEntityById(tutorId);
        TutorPaymentDetail details = tutorPaymentDetailRepository.findByUserId(tutorId)
                .orElseThrow(() -> new ResourceNotFoundException("Tutor has not set up payment details"));

        PaymentDetailResponse response = new PaymentDetailResponse();
        response.setUserId(tutor.getId());
        response.setName(tutor.getName());
        response.setUpiId(details.getUpiId());
        response.setAccountHolderName(details.getAccountHolderName());
        response.setQrCodeUrl(details.getQrCodeUrl());
        return response;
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

    private String resolveSkillName(Long skillId) {
        if (skillId == null) return "your session";
        return skillRepository.findSkillById(skillId)
                .map(Skill::getName)
                .orElse("your session");
    }

    private String formatAmount(BigDecimal amount) {
        if (amount == null) return "0";
        return amount.stripTrailingZeros().toPlainString();
    }

    private void validateParticipant(LearningRequest lr, Long currentUserId) {
        if (!lr.getRequesterId().equals(currentUserId) && !lr.getTeacherId().equals(currentUserId)) {
            throw new UnauthorizedException("You are not a participant of this payment");
        }
    }

    private void createNotificationSafe(Long userId, String type, String message, Long referenceId) {
        if (notificationService == null || userId == null) return;
        notificationService.createNotification(userId, type, message, referenceId);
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
        res.setUtrReference(payment.getUtrReference());
        res.setVerifiedByTeacher(payment.isVerifiedByTeacher());
        res.setVerifiedAt(payment.getVerifiedAt());
        res.setRejectionReason(payment.getRejectionReason());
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