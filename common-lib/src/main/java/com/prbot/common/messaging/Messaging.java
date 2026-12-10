package com.prbot.common.messaging;

public final class Messaging {
    private Messaging() {}

    public static final String EXCHANGE = "prbot.events";

    public static final String RK_PR_OPENED   = "pr.opened";
    public static final String RK_DIFF_READY  = "diff.ready";
    public static final String RK_STYLE_READY = "report.style.ready";
    public static final String RK_REVIEW_DONE = "review.completed";

    public static final String Q_FETCHER          = "repo-fetcher.pr-opened";
    public static final String Q_STYLE            = "style-analysis.diff-ready";
    public static final String Q_AGGREGATOR_STYLE = "aggregator.style-report";
    public static final String Q_COMMENTER        = "commenter.review-completed";
}