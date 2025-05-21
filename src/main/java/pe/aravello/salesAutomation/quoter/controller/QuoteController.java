package pe.aravello.salesAutomation.quoter.controller;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.aravello.salesAutomation.quoter.dto.QuoteResponse;
import pe.aravello.salesAutomation.quoter.report.ReportLoader;
import reactor.core.publisher.Mono;


@OpenAPIDefinition(tags = {
        @Tag(name = "find", description = "Find book from inventory"),
})

@Tag(name = "tag_at_class_level", description = "Books related class level tag")

@RestController
@RequestMapping("/api/quote")
public class QuoteController {

    @Autowired
    ReportLoader reportLoader;

    @Tag(name = "find")
    @Tag(name = "common_tag_at_method_level")
    @Tag(name = "findBook", description = "Find Books related tag")

    @GetMapping
    public Mono<QuoteResponse> generateQuote() throws Exception {
        var quoteResponse = new QuoteResponse();
        quoteResponse.setQuoteId("123456789");
        quoteResponse.setDescription("Cotización de prueba");
        reportLoader.generateQuotePdfToTempFile();
        return Mono.just(quoteResponse);
    }
}
