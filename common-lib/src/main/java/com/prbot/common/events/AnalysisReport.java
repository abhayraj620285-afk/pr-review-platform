package com.prbot.common.events;
import com.prbot.common.dto.Finding;
import java.util.List;
public record AnalysisReport(String analyzer, String repoFullName, int prNumber,
                             String commitSha, List<Finding> findings) {}