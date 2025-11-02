package com.kr.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Schema(description = "Event data transfer object")
public class EventDto {
    @Schema(description = "Event ID", example = "1")
    private Long id;
    
    @NotBlank(message = "Title is required")
    @Schema(description = "Event title", example = "Spring Boot Workshop")
    private String title;
    
    @Schema(description = "Event description", example = "Learn Spring Boot fundamentals")
    private String description;
    
    @NotNull(message = "Event date is required")
    @Schema(description = "Event date and time", example = "2024-12-25T10:00:00")
    private LocalDateTime eventDate;
    
    @Schema(description = "Event location", example = "Conference Room A")
    private String location;
    
    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;
    
    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}