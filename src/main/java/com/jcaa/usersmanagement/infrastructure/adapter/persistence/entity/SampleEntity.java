package com.jcaa.usersmanagement.infrastructure.adapter.persistence.entity;

public record SampleEntity(
    String id,
    String productName,
    String batchCode,
    String receivedDate,
    String status,
    String createdAt,
    String updatedAt) {}
