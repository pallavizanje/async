import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Service
public class ExportService {

    @Autowired
    private ExportRepository exportRepository;

    @Value("${export.excel.directory:${java.io.tmpdir}/excel-exports}")
    private String exportDirectory;

    private final ExecutorService executor =
            Executors.newVirtualThreadPerTaskExecutor(); // Java 21

    public String exportAsync() throws DQFException {

        try {

            Files.createDirectories(Path.of(exportDirectory));

            String fileName = "export_" + System.currentTimeMillis() + ".xlsx";
            String filePath = Path.of(exportDirectory, fileName).toString();

            CompletableFuture.runAsync(() -> {
                try {
                    generateExcel(filePath);
                } catch (Exception e) {
                    log.error("Background Excel export failed", e);
                }
            }, executor);

            return filePath;

        } catch (Exception ex) {

            log.error("Failed to start Excel export", ex);

            throw new DQFException(
                    "EXPORT_INIT_FAILED",
                    "Unable to start Excel export process"
            );
        }
    }

    private void generateExcel(String filePath) throws DQFException {

        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100);
             FileOutputStream fos = new FileOutputStream(filePath)) {

            Sheet sheet = workbook.createSheet("Export");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("ID");
            header.createCell(1).setCellValue("Name");
            header.createCell(2).setCellValue("Amount");

            int[] rowNum = {1};

            exportRepository.streamData(rs -> {

                Row row = sheet.createRow(rowNum[0]++);

                row.createCell(0).setCellValue(rs.getInt("id"));
                row.createCell(1).setCellValue(rs.getString("name"));
                row.createCell(2).setCellValue(rs.getDouble("amount"));

            });

            workbook.write(fos);

            log.info("Excel export completed successfully. File: {}", filePath);

        } catch (Exception ex) {

            log.error("Error generating Excel file", ex);

            throw new DQFException(
                    "EXCEL_GENERATION_FAILED",
                    "Failed to generate Excel file"
            );
        }
    }
}
