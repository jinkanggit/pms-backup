package com.jinkang.blogservice.model;

import lombok.Data;

@Data
public class ConsoleTotalStatModel {

    private Long articleTotal;

    private Long categoryTotal;

    private Long tagTotal;

    private Long userTotal;
}
