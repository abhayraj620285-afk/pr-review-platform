package com.prbot.common.events;
public record PullRequestOpened(String repoFullName, int prNumber, String commitSha, String author) {}