package com.hirebotx.dto.request;

import lombok.Data;

@Data
public class SearchRequest {

    private String query;
    private String skills;
    private String location;
    private String experienceLevel;
    private Integer minExperience;
    private Integer maxExperience;
    private Double minSalary;
    private Double maxSalary;
    private String employmentType;
    private Integer page = 0;
    private Integer size = 10;
    private String sortBy = "createdAt";
    private String sortDirection = "desc";
}
