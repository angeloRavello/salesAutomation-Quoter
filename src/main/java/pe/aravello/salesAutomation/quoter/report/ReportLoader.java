package pe.aravello.salesAutomation.quoter.report;

import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import org.springframework.stereotype.Component;
import org.springframework.util.ResourceUtils;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanArrayDataSource;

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

}
