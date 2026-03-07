import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SampleExportController {

    private final SampleExportService exportService;

    public SampleExportController(SampleExportService exportService) {
        this.exportService = exportService;
    }

    /**
     * POST endpoint: generates Excel and prompts browser download
     */
    @PostMapping("/export/sample")
    public ResponseEntity<byte[]> downloadSampleExcel() throws Exception {

        byte[] excelBytes = exportService.generateSampleExcel();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.set(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"sample_export.xlsx\"");

        return ResponseEntity.ok()
                .headers(headers)
                .body(excelBytes);
    }
}
