package com.codesnippet.snippetplatform.dto;

import com.codesnippet.snippetplatform.entity.SnippetCollaborator;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ShareSnippetRequest {

    @NotBlank(message = "Username is required")
    private String username;

    @NotNull(message = "Permission is required")
    private SnippetCollaborator.Permission permission;

}