package com.aquatrack.dto;

public record StoredFile(String originalFileName,
                         String storageKey,
                         String contentType,
                         Long fileSize,
                         String url) {}