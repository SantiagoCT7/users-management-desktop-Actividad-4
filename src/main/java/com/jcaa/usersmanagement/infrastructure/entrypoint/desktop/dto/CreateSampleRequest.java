package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto;

public record CreateSampleRequest(
    String id,
    String productName,
    String batchCode,
    String receivedDate) {}
