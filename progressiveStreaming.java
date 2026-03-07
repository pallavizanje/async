import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@RestController
public class ExportController {

    private final ExportRepository exportRepository;

    // Virtual threads for async execution
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor(); // Java 21

    public ExportController(ExportRepository exportRepository) {
        this.exportRepository = exportRepository;
    }

    @GetMapping("/export/download")
    public void downloadExcel(HttpServletResponse response) {
        // Set response headers immediately
        response.setContentType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader(
                HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"export.xlsx\"");

        executor.submit(() -> {
            try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) {

                Sheet sheet = workbook.createSheet("Export");

                // Header row
                Row header = sheet.createRow(0);
                header.createCell(0).setCellValue("ID");
                header.createCell(1).setCellValue("Name");
                header.createCell(2).setCellValue("Amount");

                int[] rowNum = {1};

                // Stream DB procedure and flush rows progressively
                exportRepository.streamData(rs -> {
                    Row row = sheet.createRow(rowNum[0]++);
                    row.createCell(0).setCellValue(rs.getInt("id"));
                    row.createCell(1).setCellValue(rs.getString("name"));
                    row.createCell(2).setCellValue(rs.getDouble("amount"));

                    // Flush every 100 rows so browser receives data progressively
                    if (rowNum[0] % 100 == 0) {
                        try {
                            ((SXSSFWorkbook) sheet).flushRows(50); // keep memory small
                            synchronized (response) {
                                workbook.write(response.getOutputStream());
                                response.flushBuffer(); // send data to browser
                            }
                        } catch (Exception e) {
                            log.warn("Partial flush error", e);
                        }
                    }
                });

                // Write remaining rows
                synchronized (response) {
                    workbook.write(response.getOutputStream());
                    response.flushBuffer();
                }

                log.info("Excel export completed successfully");

            } catch (Exception e) {
                log.error("Excel generation failed", e);
                try {
                    response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                } catch (Exception ignored) {}
            }
        });
    }
}
