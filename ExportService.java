import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.OutputStream;

@Slf4j
@Service
public class ExportService {

    @Autowired
    private ExportRepository exportRepository;

    public void writeExcel(OutputStream os) throws DQFException {

        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) {

            Sheet sheet = workbook.createSheet("Export");

            // Header row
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

                // Memory optimization for very large exports
                if (rowNum[0] % 1000 == 0) {
                    try {
                        ((SXSSFSheet) sheet).flushRows(500);
                    } catch (Exception e) {
                        log.warn("Error flushing rows", e);
                    }
                }

            });

            workbook.write(os);

            log.info("Excel export completed successfully");

        } catch (Exception ex) {

            log.error("Error generating Excel file", ex);

            throw new DQFException(
                    "EXCEL_GENERATION_FAILED",
                    "Failed to generate Excel file"
            );
        }
    }
}
