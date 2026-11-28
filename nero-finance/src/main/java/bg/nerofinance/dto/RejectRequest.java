package bg.nerofinance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectRequest(
        @NotBlank(message = "Причината за отказ е задължителна")
        @Size(max = 255)
        String reason
) {
}
