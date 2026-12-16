package com.learneo.session.service;

import com.learneo.common.exception.BadRequestException;
import com.learneo.common.exception.ResourceNotFoundException;
import com.learneo.common.exception.UnauthorizedException;
import com.learneo.learningrequest.entity.LearningRequest;
import com.learneo.learningrequest.repository.LearningRequestRepository;
import com.learneo.negotiation.entity.Negotiation;
import com.learneo.negotiation.repository.NegotiationRepository;
import com.learneo.notification.service.NotificationService;
import com.learneo.payment.entity.Payment;
import com.learneo.payment.repository.PaymentRepository;
import com.learneo.session.dto.SessionCreateRequest;
import com.learneo.session.dto.SessionResponse;
import com.learneo.session.entity.Session;
import com.learneo.session.repository.SessionRepository;
import com.learneo.skill.entity.Skill;
import com.learneo.skill.repository.SkillRepository;
import com.learneo.user.entity.User;
import com.learneo.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class SessionService {

    private static final String NEGOTIATION_AGREED = "AGREED";
    private static final String PAYMENT_COMPLETED = "COMPLETED";
    private static final String SESSION_SCHEDULED = "SCHEDULED";
    private static final String SESSION_COMPLETED = "COMPLETED";
    private static final String SESSION_CANCELLED = "CANCELLED";

    private static final DateTimeFormatter SCHEDULE_FORMATTER =
            DateTimeFormatter.ofPattern("MMM d, h:mm a", Locale.ENGLISH);

    private final SessionRepository sessionRepository;
    private final NegotiationRepository negotiationRepository;
    private final LearningRequestRepository learningRequestRepository;
    private final PaymentRepository paymentRepository;
    private final UserService userService;
    private final SkillRepository skillRepository;

    @Autowired(required = false)
    private NotificationService notificationService;

    public SessionService(SessionRepository sessionRepository,
                          NegotiationRepository negotiationRepository,
                          LearningRequestRepository learningRequestRepository,
                          PaymentRepository paymentRepository,
                          UserService userService,
                          SkillRepository skillRepository) {
        this.sessionRepository = sessionRepository;
        this.negotiationRepository = negotiationRepository;
        this.learningRequestRepository = learningRequestRepository;
        this.paymentRepository = paymentRepository;
        this.userService = userService;
        this.skillRepository = skillRepository;
    }

    @Transactional
    public SessionResponse createSession(Long currentUserId, SessionCreateRequest request) {
        Negotiation negotiation = negotiationRepository.findById(request.getNegotiationId())
                .orElseThrow(() -> new ResourceNotFoundException("Negotiation not found"));

        LearningRequest lr = learningRequestRepository.findById(negotiation.getLearningRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Associated Learning Request not found"));

        validateParticipant(lr, currentUserId);

        if (!NEGOTIATION_AGREED.equals(negotiation.getStatus())) {
            throw new BadRequestException("Session can only be created for AGREED negotiations");
        }

        if (negotiation.getAgreedSchedule() == null) {
            throw new BadRequestException("Agreed schedule is missing on negotiation");
        }

        Payment payment = paymentRepository.findByNegotiationId(negotiation.getId())
                .orElseThrow(() -> new BadRequestException("Payment not found for this negotiation"));

        if (!PAYMENT_COMPLETED.equals(payment.getStatus())) {
            throw new BadRequestException("Payment must be COMPLETED before scheduling a session");
        }

        if (sessionRepository.findByNegotiationId(negotiation.getId()).isPresent()) {
            throw new BadRequestException("A session already exists for this negotiation");
        }

        Session session = new Session();
        session.setNegotiationId(negotiation.getId());
        session.setPaymentId(payment.getId());
        session.setScheduledAt(negotiation.getAgreedSchedule());
        session.setStatus(SESSION_SCHEDULED);

        Long id = sessionRepository.insert(session);
        session.setId(id);

        SessionResponse response = toResponse(session, negotiation, lr);
        Long recipientId = lr.getRequesterId().equals(currentUserId) ? lr.getTeacherId() : lr.getRequesterId();
        String actorName = userService.findEntityById(currentUserId).getName();
        String timeText = formatSchedule(session.getScheduledAt());

        createNotificationSafe(
                recipientId,
                "SESSION_SCHEDULED",
                actorName + " scheduled your " + response.getSkillName() + " session" + timeText + ".",
                id
        );

        return response;
    }

    public List<SessionResponse> getMySessions(Long currentUserId) {
        List<Session> sessions = sessionRepository.findByUserId(currentUserId);
        List<SessionResponse> responses = new ArrayList<>(sessions.size());
        for (Session s : sessions) {
            Negotiation neg = negotiationRepository.findById(s.getNegotiationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Negotiation not found"));
            LearningRequest lr = learningRequestRepository.findById(neg.getLearningRequestId())
                    .orElseThrow(() -> new ResourceNotFoundException("Learning request not found"));
            responses.add(toResponse(s, neg, lr));
        }
        return responses;
    }

    public SessionResponse getSessionById(Long currentUserId, Long sessionId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));
        Negotiation neg = negotiationRepository.findById(session.getNegotiationId())
                .orElseThrow(() -> new ResourceNotFoundException("Negotiation not found"));
        LearningRequest lr = learningRequestRepository.findById(neg.getLearningRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Learning request not found"));

        validateParticipant(lr, currentUserId);
        return toResponse(session, neg, lr);
    }

    @Transactional
    public SessionResponse completeSession(Long currentUserId, Long sessionId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));
        Negotiation neg = negotiationRepository.findById(session.getNegotiationId())
                .orElseThrow(() -> new ResourceNotFoundException("Negotiation not found"));
        LearningRequest lr = learningRequestRepository.findById(neg.getLearningRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Learning request not found"));

        validateParticipant(lr, currentUserId);

        if (!SESSION_SCHEDULED.equals(session.getStatus())) {
            throw new BadRequestException("Only SCHEDULED sessions can be completed");
        }

        boolean updated = sessionRepository.updateStatus(sessionId, SESSION_COMPLETED);
        if (!updated) {
            throw new BadRequestException("Failed to mark session as COMPLETED");
        }

        session.setStatus(SESSION_COMPLETED);
        SessionResponse response = toResponse(session, neg, lr);

        Long recipientId = lr.getRequesterId().equals(currentUserId) ? lr.getTeacherId() : lr.getRequesterId();
        String actorName = userService.findEntityById(currentUserId).getName();
        createNotificationSafe(
                recipientId,
                "SESSION_COMPLETED",
                actorName + " marked your " + response.getSkillName() + " session as completed.",
                sessionId
        );

        return response;
    }

    @Transactional
    public SessionResponse cancelSession(Long currentUserId, Long sessionId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));
        Negotiation neg = negotiationRepository.findById(session.getNegotiationId())
                .orElseThrow(() -> new ResourceNotFoundException("Negotiation not found"));
        LearningRequest lr = learningRequestRepository.findById(neg.getLearningRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Learning request not found"));

        validateParticipant(lr, currentUserId);

        if (!SESSION_SCHEDULED.equals(session.getStatus())) {
            throw new BadRequestException("Only SCHEDULED sessions can be cancelled");
        }

        boolean updated = sessionRepository.updateStatus(sessionId, SESSION_CANCELLED);
        if (!updated) {
            throw new BadRequestException("Failed to cancel session");
        }

        session.setStatus(SESSION_CANCELLED);
        SessionResponse response = toResponse(session, neg, lr);

        Long recipientId = lr.getRequesterId().equals(currentUserId) ? lr.getTeacherId() : lr.getRequesterId();
        String actorName = userService.findEntityById(currentUserId).getName();
        createNotificationSafe(
                recipientId,
                "SESSION_CANCELLED",
                actorName + " cancelled your " + response.getSkillName() + " session.",
                sessionId
        );

        return response;
    }

    private String formatSchedule(LocalDateTime dt) {
        if (dt == null) return "";
        return " for " + dt.format(SCHEDULE_FORMATTER);
    }

    private void validateParticipant(LearningRequest lr, Long currentUserId) {
        if (!lr.getRequesterId().equals(currentUserId) && !lr.getTeacherId().equals(currentUserId)) {
            throw new UnauthorizedException("You are not a participant of this session");
        }
    }

    private void createNotificationSafe(Long userId, String type, String message, Long referenceId) {
        if (notificationService == null || userId == null) return;
        notificationService.createNotification(userId, type, message, referenceId);
    }

    private SessionResponse toResponse(Session session, Negotiation neg, LearningRequest lr) {
        SessionResponse res = new SessionResponse();
        res.setId(session.getId());
        res.setNegotiationId(session.getNegotiationId());
        res.setPaymentId(session.getPaymentId());
        res.setScheduledAt(session.getScheduledAt());
        res.setStatus(session.getStatus());
        res.setCreatedAt(session.getCreatedAt());
        res.setUpdatedAt(session.getUpdatedAt());

        User requester = userService.findEntityById(lr.getRequesterId());
        User teacher = userService.findEntityById(lr.getTeacherId());
        Skill skill = skillRepository.findSkillById(lr.getSkillId())
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));

        res.setRequesterId(requester.getId());
        res.setRequesterName(requester.getName());
        res.setTeacherId(teacher.getId());
        res.setTeacherName(teacher.getName());
        res.setSkillName(skill.getName());
        res.setAgreedPrice(neg.getAgreedPrice());

        return res;
    }
}