package com.basespringboot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PostRequest(
    @NotBlank(message = "Post title is mandatory")
    @Size(max = 100)
    String title,

    @Size(max = 500)
    String description
) {}