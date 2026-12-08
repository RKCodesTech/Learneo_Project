package com.learneo.session.service;

import com.learneo.common.exception.BadRequestException;
import com.learneo.common.exception.ResourceNotFoundException;
import com.learneo.common.exception.UnauthorizedException;
import com.learneo.learningrequest.entity.LearningRequest;
import com.learneo.learningrequest.repository.LearningRequestRepository;
import com.learneo.negotiation.entity.Negotiation;
import com.learneo.negotiation.repository.NegotiationRepository;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class SessionService {

    private final SessionRepository sessionRepository;
    private final NegotiationRepository negotiationRepository;
    private final PaymentRepository paymentRepository;
    private final LearningRequestRepository learningRequestRepository;
    private final UserService userService;
    private final SkillRepository skillRepository;

    public SessionService(SessionRepository sessionRepository,
                          NegotiationRepository negotiationRepository,
                          PaymentRepository paymentRepository,
                          LearningRequestRepository learningRequestRepository,
                          UserService userService,
                          SkillRepository skillRepository) {
        this.sessionRepository = sessionRepository;
        this.negotiationRepository = negotiationRepository;
        this.paymentRepository = paymentRepository;
        this.learningRequestRepository = learningRequestRepository;
        this.userService = userService;
        this.skillRepository = skillRepository;
    }

    @Transactional
    public SessionResponse createSession(Long currentUserId, SessionCreateRequest request) {
        Negotiation negotiation = negotiationRepository.findById(request.getNegotiationId())
                .orElseThrow(() -> new ResourceNotFoundException("Negotiation not found"));

        if (!"AGREED".equals(negotiation.getStatus())) {
            throw new BadRequestException("Session can only be created for AGREED negotiations");
        }

        if (negotiation.getAgreedSchedule() == null) {
            throw new BadRequestException("Agreed schedule is missing from negotiation");
        }

        Payment payment = paymentRepository.findByNegotiationId(negotiation.getId())
                .orElseThrow(() -> new BadRequestException("Payment not initiated for this negotiation"));

        if (!"COMPLETED".equals(payment.getStatus())) {
            throw new BadRequestException("Payment must be COMPLETED before creating a session");
        }

        LearningRequest lr = learningRequestRepository.findById(negotiation.getLearningRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Learning request not found"));

        if (!lr.getRequesterId().equals(currentUserId) && !lr.getTeacherId().equals(currentUserId)) {
            throw new UnauthorizedException("You are not a participant of this negotiation");
        }

        if (sessionRepository.findByNegotiationId(negotiation.getId()).isPresent()) {
            throw new BadRequestException("A session already exists for this negotiation");
        }

        Session session = new Session();
        session.setNegotiationId(negotiation.getId());
        session.setPaymentId(payment.getId());
        session.setScheduledAt(negotiation.getAgreedSchedule()); // Auto-copied
        session.setStatus("SCHEDULED");

        Long id = sessionRepository.insert(session);
        session.setId(id);

        return toResponse(session, lr);
    }

    public SessionResponse getSessionById(Long currentUserId, Long sessionId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));

        LearningRequest lr = getLearningRequestForSession(session);
        validateParticipant(lr, currentUserId);

        return toResponse(session, lr);
    }

    public List<SessionResponse> getMySessions(Long currentUserId) {
        List<Session> sessions = sessionRepository.findByUserId(currentUserId);
        List<SessionResponse> out = new ArrayList<>(sessions.size());
        for (Session session : sessions) {
            LearningRequest lr = getLearningRequestForSession(session);
            out.add(toResponse(session, lr));
        }
        return out;
    }

    @Transactional
    public SessionResponse completeSession(Long currentUserId, Long sessionId) {
        return transitionSession(currentUserId, sessionId, "COMPLETED");
    }

    @Transactional
    public SessionResponse cancelSession(Long currentUserId, Long sessionId) {
        return transitionSession(currentUserId, sessionId, "CANCELLED");
    }

    private SessionResponse transitionSession(Long currentUserId, Long sessionId, String newStatus) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));

        LearningRequest lr = getLearningRequestForSession(session);
        validateParticipant(lr, currentUserId);

        if (!"SCHEDULED".equals(session.getStatus())) {
            throw new BadRequestException("Only SCHEDULED sessions can be updated");
        }

        boolean updated = sessionRepository.updateStatus(sessionId, newStatus);
        if (!updated) {
            throw new BadRequestException("Session is no longer SCHEDULED");
        }

        session.setStatus(newStatus);
        return toResponse(session, lr);
    }

    private LearningRequest getLearningRequestForSession(Session session) {
        Negotiation negotiation = negotiationRepository.findById(session.getNegotiationId())
                .orElseThrow(() -> new ResourceNotFoundException("Negotiation not found"));
        return learningRequestRepository.findById(negotiation.getLearningRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Learning request not found"));
    }

    private void validateParticipant(LearningRequest lr, Long currentUserId) {
        if (!lr.getRequesterId().equals(currentUserId) && !lr.getTeacherId().equals(currentUserId)) {
            throw new UnauthorizedException("You are not a participant of this session");
        }
    }

    private SessionResponse toResponse(Session session, LearningRequest lr) {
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

        res.setRequesterId(lr.getRequesterId());
        res.setRequesterName(requester.getName());
        res.setTeacherId(lr.getTeacherId());
        res.setTeacherName(teacher.getName());
        res.setSkillName(skill.getName());

        return res;
    }
}