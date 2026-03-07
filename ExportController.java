import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;

@RestController
@RequestMapping("/export")
public class ExportController {

    private final ExportService exportService;

    public ExportController(ExportService exportService) {
        this.exportService = exportService;
    }

    /**
     * POST endpoint for Excel download
     */
    @PostMapping
    public ResponseEntity<byte[]> downloadExcel() throws DOFrameworkServiceException {

        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {

            exportService.exportExcel(os);

            byte[] bytes = os.toByteArray();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.set(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"export.xlsx\"");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(bytes);

        } catch (Exception e) {
            throw new DOFrameworkServiceException("EXPORT_FAILED",
                    "Failed to generate Excel", e);
        }
    }
}
