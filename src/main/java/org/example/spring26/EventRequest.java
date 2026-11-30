package org.example.spring26;

import jakarta.validation.constraints.*;

public record EventRequest(
        @NotBlank(message = "Ange ett namn.")
        @Size(max = 255, message = "Namnet får vara högst 255 tecken.")
        String name,
        @NotNull(message = "Ange latitud.")
        @DecimalMin(value = "-90.0", message = "Latitud måste vara minst -90.")
        @DecimalMax(value = "90.0", message = "Latitud får vara högst 90.")
        Double latitude,
        @NotNull(message = "Ange longitud.")
        @DecimalMin(value = "-180.0", message = "Longitud måste vara minst -180.")
        @DecimalMax(value = "180.0", message = "Longitud får vara högst 180.")
        Double longitude) {
}
