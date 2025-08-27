package pe.aravello.salesAutomation.quoter.dto;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class QuoteResponse {
    String quoteId;
    String description;
}
