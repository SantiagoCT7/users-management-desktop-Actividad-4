package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto;

public record UpdateSampleRequest(
    String id,
    String productName,
    String batchCode,
    String receivedDate,
    String status) {}
