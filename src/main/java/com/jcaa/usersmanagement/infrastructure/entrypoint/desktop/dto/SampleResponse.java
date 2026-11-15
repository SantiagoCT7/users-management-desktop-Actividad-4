package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto;

public record SampleResponse(
    String id,
    String productName,
    String batchCode,
    String receivedDate,
    String status) {}
