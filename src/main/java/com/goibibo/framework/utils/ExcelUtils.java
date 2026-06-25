package com.goibibo.framework.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExcelUtils {

    private static final Logger log = LogManager.getLogger(ExcelUtils.class);
    private static final DataFormatter formatter = new DataFormatter();

    public static List<Map<String, String>> readExcelSheet(String fileName, String sheetName) {
        List<Map<String, String>> data = new ArrayList<>();
        try (InputStream is = ExcelUtils.class.getClassLoader().getResourceAsStream(fileName);
             Workbook workbook = WorkbookFactory.create(is)) {
            if (is == null) {
                throw new RuntimeException("Excel file not found: " + fileName);
            }
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new RuntimeException("Sheet not found: " + sheetName);
            }
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                return data;
            }
            List<String> headers = new ArrayList<>();
            for (Cell cell : headerRow) {
                headers.add(formatter.formatCellValue(cell).trim());
            }
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                Map<String, String> rowMap = new HashMap<>();
                for (int j = 0; j < headers.size(); j++) {
                    Cell cell = row.getCell(j, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    rowMap.put(headers.get(j), formatter.formatCellValue(cell).trim());
                }
                data.add(rowMap);
            }
            log.info("Loaded {} rows from Excel sheet '{}' in {}", data.size(), sheetName, fileName);
        } catch (Exception e) {
            log.error("Failed to read Excel file {}", fileName, e);
            throw new RuntimeException(e);
        }
        return data;
    }
}
