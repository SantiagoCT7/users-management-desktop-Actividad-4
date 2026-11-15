package com.jcaa.usersmanagement.application.service.dto.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateSampleCommand(
    @NotBlank(message = "id must not be blank") String id,
    @NotBlank(message = "productName must not be blank")
        @Size(min = 3, message = "productName must have at least 3 characters")
        String productName,
    @NotBlank(message = "batchCode must not be blank") String batchCode,
    @NotBlank(message = "receivedDate must not be blank")
        @Pattern(
            regexp = "\\d{4}-\\d{2}-\\d{2}",
            message = "receivedDate must have the format yyyy-MM-dd")
        String receivedDate,
    @NotBlank(message = "status must not be blank") String status)
{

}
