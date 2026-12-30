package com.testingplatform.feedback_hub.feedback.controller;

import com.testingplatform.feedback_hub.feedback.dto.VoteResponse;
import com.testingplatform.feedback_hub.feedback.service.FeedbackService;
import com.testingplatform.feedback_hub.feedback.domain.FeedbackStatus;
import com.testingplatform.feedback_hub.feedback.dto.CreateFeedbackRequest;
import com.testingplatform.feedback_hub.feedback.dto.FeedbackResponse;
import com.testingplatform.feedback_hub.feedback.dto.UpdateFeedbackStatusRequest;
import com.testingplatform.feedback_hub.user.domain.User;
import com.testingplatform.feedback_hub.user.security.SecurityUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springdoc.core.converters.models.PageableAsQueryParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Feedback Management", description = "Endpoints for creating, retrieving, updating status, and deleting project feedbacks")
public class FeedbackController {

    private final FeedbackService feedbackService;

    @PostMapping("/projects/{projectPublicId}/feedbacks")
    public ResponseEntity<FeedbackResponse> createFeedback(
            @PathVariable String projectPublicId,
            @Valid @RequestBody CreateFeedbackRequest request,
            @AuthenticationPrincipal SecurityUser currentTester
    ) {
        if (currentTester == null || currentTester.getUser() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        FeedbackResponse response = feedbackService.createFeedback(projectPublicId, request, currentTester.getUser());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/projects/{projectPublicId}/feedbacks")
    @PageableAsQueryParam
    public ResponseEntity<Page<FeedbackResponse>> getFeedbacksByProject(
            @PathVariable String projectPublicId,
            @RequestParam(required = false) FeedbackStatus status,
            @ParameterObject @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        if (currentUser == null || currentUser.getUser() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (status != null) {
            return ResponseEntity.ok(feedbackService.getFeedbacksByProjectAndStatus(projectPublicId, status, pageable, currentUser.getUser()));
        }
        return ResponseEntity.ok(feedbackService.getFeedbacksByProject(projectPublicId, pageable, currentUser.getUser()));
    }

    @GetMapping("/feedbacks/{publicId}")
    public ResponseEntity<FeedbackResponse> getFeedbackByPublicId(@PathVariable String publicId, @AuthenticationPrincipal SecurityUser currentUser) {
        if (currentUser == null || currentUser.getUser() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(feedbackService.getFeedbackByPublicId(publicId, currentUser.getUser()));
    }

    @GetMapping("/feedbacks/tester/{testerPublicId}")
    @PageableAsQueryParam
    public ResponseEntity<Page<FeedbackResponse>> getFeedbacksByTester(
            @PathVariable String testerPublicId,
            @ParameterObject @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        if (currentUser == null || currentUser.getUser() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(feedbackService.getFeedbacksByTester(testerPublicId, pageable, currentUser.getUser()));
    }

    @PatchMapping("/feedbacks/{publicId}/status")
    public ResponseEntity<FeedbackResponse> updateFeedbackStatus(
            @PathVariable String publicId,
            @Valid @RequestBody UpdateFeedbackStatusRequest request,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        if (currentUser == null || currentUser.getUser() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(feedbackService.updateFeedbackStatus(publicId, request, currentUser.getUser()));
    }

    @DeleteMapping("/feedbacks/{publicId}")
    public ResponseEntity<Void> deleteFeedback(
            @PathVariable String publicId,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        if (currentUser == null || currentUser.getUser() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        feedbackService.deleteFeedback(publicId, currentUser.getUser());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/feedbacks/{publicId}/vote")
    public ResponseEntity<VoteResponse> toggleVote(
            @PathVariable String publicId,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        if (currentUser == null || currentUser.getUser() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        VoteResponse response = feedbackService.toggleVote(publicId, currentUser.getUser());
        return ResponseEntity.ok(response);
    }
}