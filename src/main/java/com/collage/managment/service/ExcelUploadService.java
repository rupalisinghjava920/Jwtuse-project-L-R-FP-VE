package com.collage.managment.service;

import com.collage.managment.entity.User;
import com.collage.managment.repo.UserRepository;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Service
public class ExcelUploadService {

    @Autowired
    private UserRepository userRepository;

    public void saveExcelData(MultipartFile file) {
        try {
            Workbook workbook = WorkbookFactory.create(file.getInputStream());
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rows = sheet.iterator();
            List<User> users = new ArrayList<>();

            int rowNumber = 0;
            while (rows.hasNext()) {
                Row currentRow = rows.next();

                if (rowNumber == 0) {
                    rowNumber++;
                    continue;
                }
                User user = new User();
                user.setName(currentRow.getCell(0).getStringCellValue());
                user.setEmail(currentRow.getCell(1).getStringCellValue());
                users.add(user);
            }
            workbook.close();
            userRepository.saveAll(users);

        } catch (IOException e) {
            throw new RuntimeException("Failed to store excel data: " + e.getMessage());
        }
    }
}

