package com.testingplatform.feedback_hub.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record CreateProjectRequest (
        @NotBlank(message = "Title must be added")
        @Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters")
        String title,

        @NotBlank(message = "Description is needed")
        @Size(min = 10, message = "Description must be at least 10 characters")
        String description,

        @NotBlank(message = "URL is needed")
        @URL(message = "Must be a correct URL")
        String liveUrl
) {}
