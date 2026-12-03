package com.basespringboot.dto;

import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReplyRequest(
    @NotBlank @Size(max = 500)
    String Reply_content,

    @NotNull 
    Long PostId
) {}

