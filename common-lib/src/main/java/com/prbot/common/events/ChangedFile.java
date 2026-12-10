package com.prbot.common.events;
public record ChangedFile(String path, String status, int additions, int deletions, String patch) {}