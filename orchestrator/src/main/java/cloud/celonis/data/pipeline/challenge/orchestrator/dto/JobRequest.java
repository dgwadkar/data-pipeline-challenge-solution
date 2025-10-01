package cloud.celonis.data.pipeline.challenge.orchestrator.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobRequest {
    
    @NotBlank(message = "Client ID is required")
    @Size(max = 100, message = "Client ID must not exceed 100 characters")
    private String clientId;
}
