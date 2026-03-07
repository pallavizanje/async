import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/export")
public class ExportController {

    @Autowired
    private ExportService exportService;

    @PostMapping("/downloadExcel")
    public ResponseEntity<String> writeToExcel() throws DQFException {

        log.info("Download Excel request received");

        try {

            String filePath = exportService.exportAsync();

            return ResponseEntity.ok(
                    "Export started successfully. File will be saved at: " + filePath
            );

        } catch (DQFException ex) {

            log.error("DQFException occurred during Excel export", ex);
            throw ex;

        } catch (Exception ex) {

            log.error("Unexpected error while exporting Excel", ex);
            throw new DQFException("EXCEL_EXPORT_FAILED",
                    "Unexpected error occurred while exporting Excel");
        }
    }
}
