package it.gov.pagopa.tpp.dto;

import it.gov.pagopa.tpp.validator.NotBlankUnicode;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RecipientIdOnWhitelistDTO {

  @Size(min = 1, max = 100, message = "The recipientId field must be between 1 and 100")
  @NotBlankUnicode(message = "recipientId must not be blank")
  private String recipientId;
}
