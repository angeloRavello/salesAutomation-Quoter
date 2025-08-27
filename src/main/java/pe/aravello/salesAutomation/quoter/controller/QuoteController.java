package pe.aravello.salesAutomation.quoter.controller;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.aravello.salesAutomation.quoter.dto.QuoteResponse;
import pe.aravello.salesAutomation.quoter.report.ReportLoader;
import reactor.core.publisher.Mono;
import java.util.Map;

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

    @GetMapping(value = "/download", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<Resource> downloadQuotePdf(
            @RequestParam(required = false) String quoteId,
            @RequestParam(required = false) String customerName) throws Exception {
        
        // Parámetros para el reporte
        Map<String, Object> params = Map.of(
            "quoteId", quoteId != null ? quoteId : "MOCK-001",
            "customerName", customerName != null ? customerName : "Cliente de Prueba"
        );

        // Generar el PDF
        Resource pdfResource = reportLoader.generateQuotePdf(params);

        // Configurar headers para la descarga
        ContentDisposition contentDisposition = ContentDisposition.builder("attachment")
                .filename("quote_" + params.get("quoteId") + ".pdf")
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfResource);
    }
}
