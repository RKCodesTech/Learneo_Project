package com.learneo.review.service;

import com.learneo.common.exception.BadRequestException;
import com.learneo.common.exception.ResourceNotFoundException;
import com.learneo.common.exception.UnauthorizedException;
import com.learneo.learningrequest.entity.LearningRequest;
import com.learneo.learningrequest.repository.LearningRequestRepository;
import com.learneo.negotiation.entity.Negotiation;
import com.learneo.negotiation.repository.NegotiationRepository;
import com.learneo.notification.service.NotificationService;
import com.learneo.review.dto.ReviewCreateRequest;
import com.learneo.review.dto.ReviewResponse;
import com.learneo.review.entity.Review;
import com.learneo.review.repository.ReviewRepository;
import com.learneo.session.entity.Session;
import com.learneo.session.repository.SessionRepository;
import com.learneo.user.entity.User;
import com.learneo.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final SessionRepository sessionRepository;
    private final NegotiationRepository negotiationRepository;
    private final LearningRequestRepository learningRequestRepository;
    private final UserService userService;

    @Autowired(required = false)
    private NotificationService notificationService;

    public ReviewService(ReviewRepository reviewRepository,
                         SessionRepository sessionRepository,
                         NegotiationRepository negotiationRepository,
                         LearningRequestRepository learningRequestRepository,
                         UserService userService) {
        this.reviewRepository = reviewRepository;
        this.sessionRepository = sessionRepository;
        this.negotiationRepository = negotiationRepository;
        this.learningRequestRepository = learningRequestRepository;
        this.userService = userService;
    }

    @Transactional
    public ReviewResponse createReview(Long currentUserId, ReviewCreateRequest request) {
        Session session = sessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));

        if (!"COMPLETED".equals(session.getStatus())) {
            throw new BadRequestException("Reviews can only be submitted for COMPLETED sessions");
        }

        Negotiation negotiation = negotiationRepository.findById(session.getNegotiationId())
                .orElseThrow(() -> new ResourceNotFoundException("Negotiation not found"));
        LearningRequest lr = learningRequestRepository.findById(negotiation.getLearningRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Learning request not found"));

        if (!lr.getRequesterId().equals(currentUserId) && !lr.getTeacherId().equals(currentUserId)) {
            throw new UnauthorizedException("You are not a participant of this session");
        }

        if (reviewRepository.findBySessionAndReviewer(session.getId(), currentUserId).isPresent()) {
            throw new BadRequestException("You have already submitted a review for this session");
        }

        Long revieweeId = lr.getRequesterId().equals(currentUserId) ? lr.getTeacherId() : lr.getRequesterId();

        Review review = new Review();
        review.setSessionId(session.getId());
        review.setReviewerId(currentUserId);
        review.setRevieweeId(revieweeId);
        review.setRating(request.getRating());
        review.setComment(request.getComment());

        Long id = reviewRepository.insert(review);
        review.setId(id);

        ReviewResponse response = toResponse(review);

        if (notificationService != null && revieweeId != null) {
            String msg = response.getReviewerName() + " left you a " + request.getRating() + "-star review for session #" + session.getId();
            notificationService.createNotification(
                    revieweeId,
                    "REVIEW_RECEIVED",
                    msg,
                    session.getId()
            );
        }

        return response;
    }

    public List<ReviewResponse> getReviewsForUser(Long userId) {
        List<Review> reviews = reviewRepository.findByRevieweeId(userId);
        List<ReviewResponse> out = new ArrayList<>(reviews.size());
        for (Review review : reviews) {
            out.add(toResponse(review));
        }
        return out;
    }

    private ReviewResponse toResponse(Review review) {
        ReviewResponse res = new ReviewResponse();
        res.setId(review.getId());
        res.setSessionId(review.getSessionId());
        res.setReviewerId(review.getReviewerId());
        res.setRevieweeId(review.getRevieweeId());
        res.setRating(review.getRating());
        res.setComment(review.getComment());
        res.setCreatedAt(review.getCreatedAt());

        User reviewer = userService.findEntityById(review.getReviewerId());
        User reviewee = userService.findEntityById(review.getRevieweeId());

        res.setReviewerName(reviewer.getName());
        res.setRevieweeName(reviewee.getName());

        return res;
    }
}