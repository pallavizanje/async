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
    public ResponseEntity<String> writeToExcel() {

        log.info("Excel export request received");

        String filePath = exportService.exportAsync();

        return ResponseEntity.ok(
                "Export started. File will be saved at: " + filePath
        );
    }
}
