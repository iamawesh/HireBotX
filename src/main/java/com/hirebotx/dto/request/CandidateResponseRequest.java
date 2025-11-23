package com.hirebotx.dto.request;

import lombok.Data;

@Data
public class CandidateResponseRequest {

    private boolean interested;

    private Integer interestLevel; // 1-5 scale

    private String responseNotes;

    private String contactMethod;
}