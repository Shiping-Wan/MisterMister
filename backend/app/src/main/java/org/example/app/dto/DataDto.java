package org.example.app.dto;

import java.time.LocalDateTime;

// objects of this type will be retrieved from the database and passed through http
public record DataDto(
        double temperature,
        double humidity,
        LocalDateTime date
)
{
}
