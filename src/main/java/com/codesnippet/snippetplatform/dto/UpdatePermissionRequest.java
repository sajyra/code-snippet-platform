package com.codesnippet.snippetplatform.dto;

import com.codesnippet.snippetplatform.entity.SnippetCollaborator;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdatePermissionRequest {

    @NotNull(message = "Permission is required")
    private SnippetCollaborator.Permission permission;

}