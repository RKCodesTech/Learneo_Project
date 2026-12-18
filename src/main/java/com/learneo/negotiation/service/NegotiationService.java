package com.learneo.negotiation.service;

import com.learneo.common.exception.BadRequestException;
import com.learneo.common.exception.ResourceNotFoundException;
import com.learneo.common.exception.UnauthorizedException;
import com.learneo.learningrequest.entity.LearningRequest;
import com.learneo.learningrequest.repository.LearningRequestRepository;
import com.learneo.negotiation.dto.*;
import com.learneo.negotiation.entity.Negotiation;
import com.learneo.negotiation.entity.NegotiationOffer;
import com.learneo.negotiation.repository.NegotiationOfferRepository;
import com.learneo.negotiation.repository.NegotiationRepository;
import com.learneo.notification.service.NotificationService;
import com.learneo.skill.entity.Skill;
import com.learneo.skill.repository.SkillRepository;
import com.learneo.user.entity.User;
import com.learneo.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class NegotiationService {

    private static final String STATUS_ACCEPTED = "ACCEPTED";
    private static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    private static final String STATUS_AGREED = "AGREED";
    private static final String STATUS_CANCELLED = "CANCELLED";

    private final NegotiationRepository negotiationRepository;
    private final NegotiationOfferRepository offerRepository;
    private final LearningRequestRepository learningRequestRepository;
    private final UserService userService;
    private final SkillRepository skillRepository;

    @Autowired(required = false)
    private NotificationService notificationService;

    public NegotiationService(NegotiationRepository negotiationRepository,
                              NegotiationOfferRepository offerRepository,
                              LearningRequestRepository learningRequestRepository,
                              UserService userService,
                              SkillRepository skillRepository) {
        this.negotiationRepository = negotiationRepository;
        this.offerRepository = offerRepository;
        this.learningRequestRepository = learningRequestRepository;
        this.userService = userService;
        this.skillRepository = skillRepository;
    }

    @Transactional
    public NegotiationResponse startNegotiation(Long currentUserId, NegotiationStartRequest request) {
        LearningRequest lr = learningRequestRepository.findById(request.getLearningRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Learning request not found"));

        if (!STATUS_ACCEPTED.equals(lr.getStatus())) {
            throw new BadRequestException("Only ACCEPTED learning requests can start a negotiation");
        }

        if (!lr.getRequesterId().equals(currentUserId) && !lr.getTeacherId().equals(currentUserId)) {
            throw new UnauthorizedException("You are not a participant of this learning request");
        }

        if (negotiationRepository.findActiveByLearningRequestId(lr.getId()).isPresent()) {
            throw new BadRequestException("An active negotiation already exists for this request");
        }

        Negotiation negotiation = new Negotiation();
        negotiation.setLearningRequestId(lr.getId());
        negotiation.setStatus(STATUS_IN_PROGRESS);
        negotiation.setAgreedPrice(null);
        negotiation.setAgreedSchedule(null);

        try {
            Long newId = negotiationRepository.insert(negotiation);
            negotiation.setId(newId);
        } catch (DuplicateKeyException e) {
            throw new BadRequestException("An active negotiation already exists for this request (concurrency)");
        }

        return toNegotiationResponse(negotiation, lr);
    }

    @Transactional
    public NegotiationOfferResponse makeOffer(Long currentUserId, Long negotiationId, NegotiationOfferRequest request) {
        Negotiation negotiation = getValidNegotiation(negotiationId);
        LearningRequest lr = getLearningRequestForNegotiation(negotiation);
        validateParticipant(lr, currentUserId);

        offerRepository.findLatestByNegotiationId(negotiationId).ifPresent(latestOffer -> {
            if (latestOffer.getSenderId().equals(currentUserId)) {
                throw new BadRequestException("You cannot send two offers in a row. Wait for the other party to respond.");
            }
        });

        NegotiationOffer offer = new NegotiationOffer();
        offer.setNegotiationId(negotiationId);
        offer.setSenderId(currentUserId);
        offer.setOfferedPrice(request.getOfferedPrice());
        offer.setProposedSchedule(request.getProposedSchedule());
        offer.setMessage(request.getMessage());

        Long newId = offerRepository.insert(offer);
        offer.setId(newId);

        NegotiationOfferResponse response = toOfferResponse(offer);
        String skillName = resolveSkillName(lr.getSkillId());
        Long recipientId = getOtherParticipantId(lr, currentUserId);

        createNotificationSafe(
                recipientId,
                "NEGOTIATION_OFFER",
                response.getSenderName() + " sent an offer of ₹" + formatAmount(offer.getOfferedPrice()) + " for " + skillName + ".",
                negotiationId
        );

        return response;
    }

    @Transactional
    public NegotiationResponse acceptOffer(Long currentUserId, Long negotiationId) {
        Negotiation negotiation = getValidNegotiation(negotiationId);
        LearningRequest lr = getLearningRequestForNegotiation(negotiation);
        validateParticipant(lr, currentUserId);

        NegotiationOffer latestOffer = offerRepository.findLatestByNegotiationId(negotiationId)
                .orElseThrow(() -> new BadRequestException("No offers exist to accept"));

        if (latestOffer.getSenderId().equals(currentUserId)) {
            throw new BadRequestException("You cannot accept your own offer");
        }

        boolean updated = negotiationRepository.updateStatusAndAgreedTerms(
                negotiationId, STATUS_AGREED, latestOffer.getOfferedPrice(), latestOffer.getProposedSchedule());

        if (!updated) {
            throw new BadRequestException("Negotiation is no longer in progress");
        }

        negotiation.setStatus(STATUS_AGREED);
        negotiation.setAgreedPrice(latestOffer.getOfferedPrice());
        negotiation.setAgreedSchedule(latestOffer.getProposedSchedule());

        NegotiationResponse response = toNegotiationResponse(negotiation, lr);
        String actorName = userService.findEntityById(currentUserId).getName();
        Long recipientId = getOtherParticipantId(lr, currentUserId);

        createNotificationSafe(
                recipientId,
                "NEGOTIATION_AGREED",
                actorName + " accepted the ₹" + formatAmount(latestOffer.getOfferedPrice()) + " offer for " + response.getSkillName() + ".",
                negotiationId
        );

        return response;
    }

    @Transactional
    public NegotiationResponse cancelNegotiation(Long currentUserId, Long negotiationId) {
        Negotiation negotiation = getValidNegotiation(negotiationId);
        LearningRequest lr = getLearningRequestForNegotiation(negotiation);
        validateParticipant(lr, currentUserId);

        boolean updated = negotiationRepository.updateStatusAndAgreedTerms(
                negotiationId, STATUS_CANCELLED, null, null);

        if (!updated) {
            throw new BadRequestException("Negotiation is no longer in progress");
        }

        negotiation.setStatus(STATUS_CANCELLED);

        NegotiationResponse response = toNegotiationResponse(negotiation, lr);
        String actorName = userService.findEntityById(currentUserId).getName();
        Long recipientId = getOtherParticipantId(lr, currentUserId);

        createNotificationSafe(
                recipientId,
                "NEGOTIATION_CANCELLED",
                actorName + " cancelled the negotiation for " + response.getSkillName() + ".",
                negotiationId
        );

        return response;
    }

    public NegotiationResponse getNegotiationById(Long currentUserId, Long negotiationId) {
        Negotiation negotiation = negotiationRepository.findById(negotiationId)
                .orElseThrow(() -> new ResourceNotFoundException("Negotiation not found"));

        LearningRequest lr = getLearningRequestForNegotiation(negotiation);
        validateParticipant(lr, currentUserId);

        return toNegotiationResponse(negotiation, lr);
    }

    public NegotiationResponse getActiveByLearningRequestId(Long currentUserId, Long learningRequestId) {
        LearningRequest lr = learningRequestRepository.findById(learningRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Learning request not found"));
        validateParticipant(lr, currentUserId);

        Negotiation negotiation = negotiationRepository.findActiveByLearningRequestId(learningRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("No active negotiation found for this request"));

        return toNegotiationResponse(negotiation, lr);
    }

    public List<NegotiationOfferResponse> getOffers(Long currentUserId, Long negotiationId) {
        Negotiation negotiation = negotiationRepository.findById(negotiationId)
                .orElseThrow(() -> new ResourceNotFoundException("Negotiation not found"));

        LearningRequest lr = getLearningRequestForNegotiation(negotiation);
        validateParticipant(lr, currentUserId);

        List<NegotiationOffer> offers = offerRepository.findByNegotiationId(negotiationId);
        List<NegotiationOfferResponse> out = new ArrayList<>(offers.size());
        for (NegotiationOffer offer : offers) {
            out.add(toOfferResponse(offer));
        }
        return out;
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

    private Negotiation getValidNegotiation(Long negotiationId) {
        Negotiation negotiation = negotiationRepository.findById(negotiationId)
                .orElseThrow(() -> new ResourceNotFoundException("Negotiation not found"));
        if (!STATUS_IN_PROGRESS.equals(negotiation.getStatus())) {
            throw new BadRequestException("Negotiation is not in progress");
        }
        return negotiation;
    }

    private LearningRequest getLearningRequestForNegotiation(Negotiation negotiation) {
        return learningRequestRepository.findById(negotiation.getLearningRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Associated Learning Request not found"));
    }

    private void validateParticipant(LearningRequest lr, Long currentUserId) {
        if (!lr.getRequesterId().equals(currentUserId) && !lr.getTeacherId().equals(currentUserId)) {
            throw new UnauthorizedException("You are not a participant of this negotiation");
        }
    }

    private Long getOtherParticipantId(LearningRequest lr, Long currentUserId) {
        return lr.getRequesterId().equals(currentUserId) ? lr.getTeacherId() : lr.getRequesterId();
    }

    private void createNotificationSafe(Long userId, String type, String message, Long referenceId) {
        if (notificationService == null || userId == null) return;
        notificationService.createNotification(userId, type, message, referenceId);
    }

    private NegotiationResponse toNegotiationResponse(Negotiation negotiation, LearningRequest lr) {
        NegotiationResponse response = new NegotiationResponse();
        response.setId(negotiation.getId());
        response.setLearningRequestId(negotiation.getLearningRequestId());
        response.setStatus(negotiation.getStatus());
        response.setAgreedPrice(negotiation.getAgreedPrice());
        response.setAgreedSchedule(negotiation.getAgreedSchedule());
        response.setCreatedAt(negotiation.getCreatedAt());
        response.setUpdatedAt(negotiation.getUpdatedAt());

        response.setRequesterId(lr.getRequesterId());
        response.setTeacherId(lr.getTeacherId());

        User requester = userService.findEntityById(lr.getRequesterId());
        User teacher = userService.findEntityById(lr.getTeacherId());
        response.setRequesterName(requester.getName());
        response.setTeacherName(teacher.getName());

        Skill skill = skillRepository.findSkillById(lr.getSkillId())
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));
        response.setSkillName(skill.getName());

        offerRepository.findLatestByNegotiationId(negotiation.getId())
                .ifPresent(latest -> response.setLatestOffer(toOfferResponse(latest)));

        return response;
    }

    private NegotiationOfferResponse toOfferResponse(NegotiationOffer offer) {
        NegotiationOfferResponse response = new NegotiationOfferResponse();
        response.setId(offer.getId());
        response.setNegotiationId(offer.getNegotiationId());
        response.setSenderId(offer.getSenderId());
        response.setOfferedPrice(offer.getOfferedPrice());
        response.setProposedSchedule(offer.getProposedSchedule());
        response.setMessage(offer.getMessage());
        response.setCreatedAt(offer.getCreatedAt());

        User sender = userService.findEntityById(offer.getSenderId());
        response.setSenderName(sender.getName());

        return response;
    }
}