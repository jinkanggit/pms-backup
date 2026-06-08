package com.jinkang.blogservice.model;

import lombok.Data;

@Data
public class ConsoleTotalStatModel {

    private Long articleTotal;

    private Long categoryTotal;

    private Long tagTotal;

    private Long userTotal;

    private Boolean ossEnabled;

    private Long ossUsedMB;

    private Long ossTotalMB;
    private Long eventPending;
    private Long eventOverdue;
    private Long rssUnread;
    private Long bookmarkTotal;
    private Long photoTotal;
    private Long albumTotal;
}
