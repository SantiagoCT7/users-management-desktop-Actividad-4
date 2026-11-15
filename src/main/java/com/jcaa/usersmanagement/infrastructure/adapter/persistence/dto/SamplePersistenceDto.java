package com.jcaa.usersmanagement.infrastructure.adapter.persistence.dto;

public record SamplePersistenceDto(
    String id,
    String productName,
    String batchCode,
    String receivedDate,
    String status,
    String createdAt,
    String updatedAt) {}
