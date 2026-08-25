package com.housing.config;

import com.housing.model.PropertyData;
import com.housing.repository.PropertyDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final PropertyDataRepository repository;

    @Override
    public void run(String... args) throws Exception {
        // Check if data already exists
        if (repository.count() > 0) {
            log.info("Data already loaded. Skipping initialization.");
            return;
        }

        log.info("Loading housing data from Excel...");

        try {
            // Load Excel file
            ClassPathResource resource = new ClassPathResource("data/housing.xlsx");
            InputStream inputStream = resource.getInputStream();
            Workbook workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheetAt(0);

            List<PropertyData> properties = new ArrayList<>();

            // Skip header row
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                PropertyData property = new PropertyData();
                property.setCrim(getNumericValue(row.getCell(0)));
                property.setZn(getNumericValue(row.getCell(1)));
                property.setIndus(getNumericValue(row.getCell(2)));
                property.setChas(getNumericValue(row.getCell(3)));
                property.setNox(getNumericValue(row.getCell(4)));
                property.setRm(getNumericValue(row.getCell(5)));
                property.setAge(getNumericValue(row.getCell(6)));
                property.setDis(getNumericValue(row.getCell(7)));
                property.setRad(getNumericValue(row.getCell(8)));
                property.setTax(getNumericValue(row.getCell(9)));
                property.setPtRatio(getNumericValue(row.getCell(10)));
                property.setB(getNumericValue(row.getCell(11)));
                property.setLstat(getNumericValue(row.getCell(12)));
                property.setPrice(getNumericValue(row.getCell(13)));

                // Generate location based on features (for demo)
                property.setLocation(generateLocation(property));

                properties.add(property);
            }

            workbook.close();

            // Save to database
            repository.saveAll(properties);
            log.info("Successfully loaded {} properties", properties.size());

        } catch (Exception e) {
            log.error("Failed to load data: {}", e.getMessage(), e);
            // Create sample data if file not found
            createSampleData();
        }
    }

    private double getNumericValue(Cell cell) {
        if (cell == null) return 0.0;
        return switch (cell.getCellType()) {
            case NUMERIC -> cell.getNumericCellValue();
            case STRING -> {
                try {
                    yield Double.parseDouble(cell.getStringCellValue());
                } catch (NumberFormatException e) {
                    yield 0.0;
                }
            }
            default -> 0.0;
        };
    }

    private String generateLocation(PropertyData property) {
        // Simple location generation based on features
        double score = property.getTax() / 1000 + property.getPtRatio() / 20;
        if (score < 0.5) return "Downtown";
        if (score < 1.0) return "Midtown";
        if (score < 1.5) return "Suburbs";
        return "Rural";
    }

    private void createSampleData() {
        log.info("Creating sample data...");
        List<PropertyData> sampleData = new ArrayList<>();

        // Generate 100 sample properties
        for (int i = 0; i < 100; i++) {
            PropertyData property = new PropertyData();
            property.setCrim(Math.random() * 10);
            property.setZn(Math.random() * 50);
            property.setIndus(Math.random() * 20);
            property.setChas(Math.random() > 0.5 ? 1 : 0);
            property.setNox(Math.random() * 0.8);
            property.setRm(5 + Math.random() * 3);
            property.setAge(Math.random() * 100);
            property.setDis(2 + Math.random() * 8);
            property.setRad(Math.random() * 10);
            property.setTax(200 + Math.random() * 400);
            property.setPtRatio(10 + Math.random() * 10);
            property.setB(300 + Math.random() * 100);
            property.setLstat(Math.random() * 20);
            property.setPrice(100000 + Math.random() * 400000);
            property.setLocation(generateLocation(property));
            sampleData.add(property);
        }

        repository.saveAll(sampleData);
        log.info("Created {} sample properties", sampleData.size());
    }
}