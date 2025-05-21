package pe.aravello.salesAutomation.quoter.dto;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Value;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level= AccessLevel.PRIVATE)
@Data
public class QuoteResponse {
    String quoteId;
    String description;
}
