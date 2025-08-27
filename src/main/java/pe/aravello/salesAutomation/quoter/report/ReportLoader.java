package pe.aravello.salesAutomation.quoter.report;

import net.sf.jasperreports.engine.util.JRLoader;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.util.ResourceUtils;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanArrayDataSource;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

import java.io.File;
import java.io.InputStream;
import java.util.*;

import static pe.aravello.salesAutomation.quoter.report.QuoteTemplateConstant.*;

@Component
public class ReportLoader {


    public String generateQuotePdfToTempFile() throws Exception {
        // Load the compiled Jasper report from resources
        File quoteTemplateFile = ResourceUtils.getFile("classpath:reports/Quote.jasper");
        JasperReport jasperReport = (JasperReport) JRLoader.loadObject(quoteTemplateFile);

        // Dummy data for testdataset (fields a1, a2)
        Map<String, String> row1 = new HashMap<>();
        row1.put(QUANTITY, "Value A1-1");
        row1.put(UNIT, "Value A2-1");
        row1.put(DESCRIPTION, "Value A2-1");
        row1.put(LENGTH, "Value A2-1");
        row1.put(WIDTH, "Value A2-1");
        row1.put(HEIGHT, "Value A2-1");
        row1.put(PRICE_UNIT, "Value A2-1");
        row1.put(PRICE_ITEM, "Value A2-1");
        List rows = new ArrayList();
        rows.add(row1);
        rows.add(row1);

        JRBeanArrayDataSource dataSource = new JRBeanArrayDataSource(rows.toArray());

        // Load logo.png as InputStream
//        File companyLogo = ResourceUtils.getFile("company/logo.png");
        InputStream companyLogo = ResourceUtils.getURL("classpath:company/logo.png").openStream();
        if (companyLogo == null) throw new RuntimeException("logo.png not found");

        // Parameters
        Map<String, Object> params = new HashMap<>();
        params.put("company_logo", companyLogo);
        params.put("company_name", "ByR EcoBoxes S.A.C.");
        params.put("quote_items", dataSource);

        // Fill the report
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, dataSource);

        // Create a temp file with random name
        java.io.File tempFile = java.io.File.createTempFile("quote_", ".pdf");
        JasperExportManager.exportReportToPdfFile(jasperPrint, tempFile.getAbsolutePath());

        // Print absolute path to console
        System.out.println("PDF generated at: " + tempFile.getAbsolutePath());

        return tempFile.getAbsolutePath();
    }

    public Resource generateQuotePdf(Map<String, Object> customParams) throws Exception {
        // Cargar plantilla compilada
        File quoteTemplateFile = ResourceUtils.getFile("classpath:reports/Quotation_report.jasper");
        JasperReport jasperReport = (JasperReport) JRLoader.loadObject(quoteTemplateFile);

        // Cargar logo
        InputStream companyLogo = loadLogoImage();

        // Parámetros base
        Map<String, Object> params = new HashMap<>();
        params.put("company_logo", companyLogo);
        params.put("head_title", "ByR EcoBoxes S.A.C.");
        params.put("head_address", "Prueba");
        params.put("head_phone", "12345");
        params.put("head_email", "chicho@hotline.com");
        params.put("head_quotation", "COTIZACIÓN 12345");

        // Parámetros del cliente
        params.put("client_document", "12345");
        params.put("client_name", "12345");
        params.put("client_contact", "12345");
        params.put("client_date", "12345");
        params.put("client_city", "12345");
        params.put("client_phone", "12345");
        params.put("client_address", "12345");
        params.put("client_email", "12345");
        params.put("client_discount", "12345");
        params.put("client_payment", "12345");

        // Agregar parámetros personalizados si existen
        if (customParams != null) {
            params.putAll(customParams);
        }

        List<Map<String, String>> items = new ArrayList<>();
        Map<String, String> item1 = new HashMap<>();
        item1.put("product_quantity", "2");
        item1.put("product_unit", "UND");
        item1.put("product_name", "Caja de cartón");
        item1.put("product_length", "1.5");
        item1.put("product_width", "1.5");
        item1.put("product_height", "1.5");
        item1.put("product_unit_value", "25.00");
        item1.put("product_total_value", "25.00");
        items.add(item1);
        Map<String, String> item2 = new HashMap<>();
        item2.put("product_quantity", "3");
        item2.put("product_unit", "UND");
        item2.put("product_name", "Cajas ecológicas");
        item2.put("product_length", "2.0");
        item2.put("product_width", "1.0");
        item2.put("product_height", "0.5");
        item2.put("product_unit_value", "15.00");
        item2.put("product_total_value", "45.00");
        items.add(item2);

        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(items);
        params.put("quote_items", dataSource);

        params.put("quote_total", "751.00");
        params.put("quote_subtotal", "751.00");
        params.put("quote_igv", "00.00");
        params.put("quote_delivery_date", "FECHA DE ENTREGA: 4 DIAS HABILES");
        params.put("payment_methods", "BCP - CTA Ahorros Soles:194-90864135-0-52");
        params.put("quote_validity", "Validez de la proforma: 7 dias");
        params.put("employee_name", "JERRY EMILIO BALBIN AGUILAR");
        params.put("employee_phone", "Teléfono: 12345");

        // Generar reporte
        JasperPrint jasperPrint = JasperFillManager.fillReport(
        jasperReport,
        params,
        dataSource
    );

        if (jasperPrint.getPages().isEmpty()) {
            throw new RuntimeException("El informe no generó páginas. Verifica los parámetros y el diseño del reporte.");
        }

        // Exportar a PDF
        return new ByteArrayResource(JasperExportManager.exportReportToPdf(jasperPrint));
    }

    private InputStream loadLogoImage() throws Exception {
        InputStream logoStream = getClass().getResourceAsStream("/company/logo.png");
        if (logoStream == null) {
            throw new RuntimeException("No se encontró el archivo logo.png en classpath:/company/");
        }
        return logoStream;
    }

}
