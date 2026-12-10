package com.prbot.common.events;
import com.prbot.common.dto.Finding;
import java.util.List;
public record ReviewCompleted(String repoFullName, int prNumber, String commitSha, String verdict,
                              List<Finding> findings, List<String> missingAnalyzers) {}