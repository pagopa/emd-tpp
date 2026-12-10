package it.gov.pagopa.tpp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RecipientIdOnWhitelistDTO {

  @Pattern(regexp = "^[A-Z0-9]{16}$", message = "Invalid recipientId format")
  @NotBlank(message = "recipientId must not be blank")
  private String recipientId;
}
