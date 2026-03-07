package com.example.export.service;

import com.example.export.repository.ExportRepository;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.FileOutputStream;
import java.sql.ResultSet;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ExportService {

    @Autowired
    private ExportRepository exportRepository;

    // Thread pool for background export
    private final static int THREADS = 5;
    private final static var executor = Executors.newFixedThreadPool(THREADS);

    public void exportDataToFileAsync(String filePath) {

        CompletableFuture.runAsync(() -> {
            try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) {

                Sheet sheet = workbook.createSheet("Data");

                // 1️⃣ Write header immediately
                Row header = sheet.createRow(0);
                header.createCell(0).setCellValue("ID");
                header.createCell(1).setCellValue("Name");
                header.createCell(2).setCellValue("Amount");

                AtomicInteger rowNum = new AtomicInteger(1);

                // 2️⃣ Stream rows from PostgreSQL
                exportRepository.streamProcedureRows((ResultSet rs) -> {
                    try {
                        Row row = sheet.createRow(rowNum.getAndIncrement());
                        row.createCell(0).setCellValue(rs.getInt("id"));
                        row.createCell(1).setCellValue(rs.getString("name"));
                        row.createCell(2).setCellValue(rs.getBigDecimal("amount").doubleValue());
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });

                // 3️⃣ Write workbook to disk
                try (FileOutputStream fos = new FileOutputStream(filePath)) {
                    workbook.write(fos);
                }

                System.out.println("Export completed successfully: " + filePath);

            } catch (Exception e) {
                System.err.println("Export failed: " + e.getMessage());
            }
        }, executor);
    }
}
