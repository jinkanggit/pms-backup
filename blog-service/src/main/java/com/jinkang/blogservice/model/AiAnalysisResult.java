package com.jinkang.blogservice.model;

import lombok.Data;

import java.util.List;

@Data
public class AiAnalysisResult {

    private String description;

    private List<String> tags;
}
