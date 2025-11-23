package com.hirebotx.dto.request;

import com.hirebotx.entities.EmailTemplate;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EmailTemplateRequest {

    @NotBlank(message = "Template name is required")
    private String name;

    @NotBlank(message = "Subject is required")
    private String subject;

    @NotBlank(message = "Body is required")
    private String body;

    private EmailTemplate.TemplateType type;

    private Boolean isDefault = false;

    private String variablesUsed;
}