import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.OutputStream;
import java.util.List;

@Service
public class ExportService {

    private final ExportRepository exportRepository;
    private final Dao dao; // Your DAO for findTableHeaders

    public ExportService(ExportRepository exportRepository, Dao dao) {
        this.exportRepository = exportRepository;
        this.dao = dao;
    }

    public void exportExcel(OutputStream os) throws DOFrameworkServiceException {

        try (SXSSFWorkbook wb = new SXSSFWorkbook(100)) {

            // Header style
            CellStyle headerStyle = wb.createCellStyle();
            Font font = wb.createFont();
            font.setBold(true);
            font.setFontHeightInPoints((short) 10);
            font.setFontName("Arial");
            headerStyle.setFont(font);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            // Multi-sheet creation
            createSheet(wb, "T_DQP_OMD_API_DEF_VLDN", "CALL export_procedure_api_def()", headerStyle);
            createSheet(wb, "T_DQP_OMD_API_VLDN_RULE_RELN", "CALL export_procedure_rule_reln()", headerStyle);
            createSheet(wb, "T_DQP_OMD_APP_SYS", "CALL export_procedure_app_sys()", headerStyle);
            createSheet(wb, "T_DQP_OMD_BUS_TOWERS", "CALL export_procedure_bus_towers()", headerStyle);

            wb.write(os);
            os.flush();

        } catch (Exception e) {
            throw new DOFrameworkServiceException("EXCEL_EXPORT_FAILED",
                    "Failed to generate Excel file", e);
        }
    }

    private void createSheet(SXSSFWorkbook wb, String sheetName, String procedureCall, CellStyle style) {

        SXSSFSheet sheet = (SXSSFSheet) wb.createSheet(sheetName);
        sheet.setDefaultColumnWidth(30);

        // Headers dynamically fetched from DAO
        List<String> headers = dao.findTableHeaders(sheetName.toLowerCase());

        // Create header row
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.size(); i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers.get(i).toUpperCase());
            cell.setCellStyle(style);
        }

        final int[] rowNum = {1};

        // Stream rows from procedure
        exportRepository.streamData(rs -> {
            Row row = sheet.createRow(rowNum[0]++);
            try {
                for (int i = 0; i < headers.size(); i++) {
                    Object value = rs.getObject(headers.get(i));
                    if (value != null) row.createCell(i).setCellValue(value.toString());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            // Memory optimization
            if (rowNum[0] % 1000 == 0) {
                try {
                    sheet.flushRows(500);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

        }, procedureCall);
    }
}
