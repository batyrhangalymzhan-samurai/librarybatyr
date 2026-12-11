package com.example.library.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AuthorRequest(
        @NotBlank String fullName,
        @NotNull @Positive Integer birthYear) {
}
