package com.example.export.controller;

import com.example.export.service.ExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/export")
public class ExportController {

    @Autowired
    private ExportService exportService;

    @PostMapping
    public ResponseEntity<Map<String, String>> startExport() {

        String filePath = "C:/exports/export_" + System.currentTimeMillis() + ".xlsx";

        // 1️⃣ Start export in background
        exportService.exportDataToFileAsync(filePath);

        // 2️⃣ Immediately return success message
        return ResponseEntity.ok(Map.of(
                "message", "Export started successfully.",
                "filePath", filePath
        ));
    }
}
