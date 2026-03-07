import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.OutputStream;

@Slf4j
@RestController
@RequestMapping("/export")
public class ExportController {

    @Autowired
    private ExportService exportService;

    @GetMapping("/downloadExcel")
    public void writeToExcel(HttpServletResponse response) throws DQFException {

        log.info("Excel download request received");

        try {

            response.setContentType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

            response.setHeader(
                "Content-Disposition",
                "attachment; filename=OMD_export.xlsx"
            );

            OutputStream os = response.getOutputStream();

            exportService.writeExcel(os);

            os.flush();

        } catch (Exception e) {

            log.error("Excel download failed", e);

            throw new DQFException(
                "EXCEL_DOWNLOAD_FAILED",
                "Failed to download Excel file"
            );
        }
    }
}
