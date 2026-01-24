package com.codesnippet.snippetplatform.dto;

import lombok.Data;

@Data
public class UpdateSnippetRequest {

    private String title;
    private String content;
    private String language;
}
