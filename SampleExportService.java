import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.List;

@Service
public class SampleExportService {

    public byte[] generateSampleExcel() throws Exception {

        try (SXSSFWorkbook wb = new SXSSFWorkbook(100);
             ByteArrayOutputStream os = new ByteArrayOutputStream()) {

            // Header style
            CellStyle headerStyle = wb.createCellStyle();
            Font font = wb.createFont();
            font.setBold(true);
            font.setFontHeightInPoints((short) 10);
            font.setFontName("Arial");
            headerStyle.setFont(font);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            // Sheet 1
            createSheet(wb, "T_DQP_OMD_API_DEF_VLDN", headerStyle,
                    Arrays.asList("ID", "Name", "Amount"),
                    Arrays.asList(
                            Arrays.asList("1", "Alice", "1000"),
                            Arrays.asList("2", "Bob", "2000"),
                            Arrays.asList("3", "Charlie", "3000")
                    )
            );

            // Sheet 2
            createSheet(wb, "T_DQP_OMD_API_VLDN_RULE_RELN", headerStyle,
                    Arrays.asList("RuleID", "RuleName", "Status"),
                    Arrays.asList(
                            Arrays.asList("R1", "Rule A", "Active"),
                            Arrays.asList("R2", "Rule B", "Inactive")
                    )
            );

            // Sheet 3
            createSheet(wb, "T_DQP_OMD_APP_SYS", headerStyle,
                    Arrays.asList("AppID", "AppName"),
                    Arrays.asList(
                            Arrays.asList("APP1", "FinanceApp"),
                            Arrays.asList("APP2", "HRApp")
                    )
            );

            // Sheet 4
            createSheet(wb, "T_DQP_OMD_BUS_TOWERS", headerStyle,
                    Arrays.asList("TowerID", "TowerName"),
                    Arrays.asList(
                            Arrays.asList("T1", "TowerOne"),
                            Arrays.asList("T2", "TowerTwo")
                    )
            );

            // Write workbook to output stream
            wb.write(os);
            return os.toByteArray();
        }
    }

    private void createSheet(SXSSFWorkbook wb,
                             String sheetName,
                             CellStyle style,
                             List<String> headers,
                             List<List<String>> dataRows) {

        Sheet sheet = wb.createSheet(sheetName);
        sheet.setDefaultColumnWidth(25);

        // Header row
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.size(); i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers.get(i));
            cell.setCellStyle(style);
        }

        // Data rows
        for (int r = 0; r < dataRows.size(); r++) {
            Row row = sheet.createRow(r + 1);
            List<String> rowData = dataRows.get(r);
            for (int c = 0; c < rowData.size(); c++) {
                row.createCell(c).setCellValue(rowData.get(c));
            }
        }
    }
}
