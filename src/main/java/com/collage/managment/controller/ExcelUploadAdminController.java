package com.collage.managment.controller;

import com.collage.managment.service.ExcelUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/admin")
public class ExcelUploadAdminController {

    @Autowired
    private ExcelUploadService excelUploadService;

    @PostMapping("/upload-excel")
    public ResponseEntity<String> uploadExcelFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Please select an Excel file!");
        }

        try {
            excelUploadService.saveExcelData(file);
            return ResponseEntity.ok("File uploaded and data saved successfully!");
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Failed to upload: " + e.getMessage());
        }
    }
}
