package com.prbot.common.dto;
public record Finding(String analyzer, String ruleId, Severity severity,
                      String file, int line, String message) {}