package com.prbot.common.events;
import java.util.List;
public record DiffReady(String repoFullName, int prNumber, String commitSha, List<ChangedFile> files) {}