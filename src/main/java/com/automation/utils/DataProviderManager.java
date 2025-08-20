package com.automation.utils;

import com.automation.exceptions.AutomationException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.testng.annotations.DataProvider;

import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class DataProviderManager {

    private static final Logger logger = LogManager.getLogger(DataProviderManager.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Generic Excel data provider
     */
    @DataProvider(name = "excelDataProvider")
    public static Object[][] getExcelData() {
        String filePath = System.getProperty("excel.file.path");
        String sheetName = System.getProperty("excel.sheet.name", "Sheet1");

        if (filePath == null) {
            throw new AutomationException("Excel file path not provided. Use -Dexcel.file.path=<path>");
        }

        return readExcelData(filePath, sheetName);
    }

    /**
     * Generic CSV data provider
     */
    @DataProvider(name = "csvDataProvider")
    public static Object[][] getCsvData() {
        String filePath = System.getProperty("csv.file.path");

        if (filePath == null) {
            throw new AutomationException("CSV file path not provided. Use -Dcsv.file.path=<path>");
        }

        return readCsvData(filePath);
    }

    /**
     * Generic JSON data provider
     */
    @DataProvider(name = "jsonDataProvider")
    public static Object[][] getJsonData() {
        String filePath = System.getProperty("json.file.path");

        if (filePath == null) {
            throw new AutomationException("JSON file path not provided. Use -Djson.file.path=<path>");
        }

        return readJsonData(filePath);
    }

    /**
     * Read Excel data from specified file and sheet
     */
    public static Object[][] readExcelData(String filePath, String sheetName) {
        logger.info("Reading Excel data from: {} - Sheet: {}", filePath, sheetName);

        try (FileInputStream fileInputStream = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fileInputStream)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new AutomationException("Sheet not found: " + sheetName);
            }

            int totalRows = sheet.getLastRowNum();
            if (totalRows <= 0) {
                throw new AutomationException("No data found in sheet: " + sheetName);
            }

            // Get header row to determine number of columns
            Row headerRow = sheet.getRow(0);
            int totalColumns = headerRow.getLastCellNum();

            // Create data array (excluding header row)
            Object[][] data = new Object[totalRows][1];

            for (int i = 1; i <= totalRows; i++) {
                Row currentRow = sheet.getRow(i);
                Map<String, String> rowData = new HashMap<>();

                for (int j = 0; j < totalColumns; j++) {
                    Cell headerCell = headerRow.getCell(j);
                    Cell dataCell = currentRow != null ? currentRow.getCell(j) : null;

                    String headerValue = getCellValueAsString(headerCell);
                    String cellValue = getCellValueAsString(dataCell);

                    rowData.put(headerValue, cellValue);
                }

                data[i - 1][0] = rowData;
            }

            logger.info("Successfully read {} rows from Excel file", totalRows);
            return data;

        } catch (IOException e) {
            logger.error("Failed to read Excel file: " + filePath, e);
            throw new AutomationException("Failed to read Excel data", e);
        }
    }

    /**
     * Read Excel data with specific row and column range
     */
    public static Object[][] readExcelData(String filePath, String sheetName, int startRow, int endRow, int startCol, int endCol) {
        logger.info("Reading Excel data from: {} - Sheet: {} [Rows: {}-{}, Cols: {}-{}]",
                filePath, sheetName, startRow, endRow, startCol, endCol);

        try (FileInputStream fileInputStream = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fileInputStream)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new AutomationException("Sheet not found: " + sheetName);
            }

            int totalRows = endRow - startRow + 1;
            int totalColumns = endCol - startCol + 1;

            Object[][] data = new Object[totalRows - 1][1]; // Exclude header row

            // Get headers
            Row headerRow = sheet.getRow(startRow);
            String[] headers = new String[totalColumns];
            for (int j = 0; j < totalColumns; j++) {
                Cell headerCell = headerRow.getCell(startCol + j);
                headers[j] = getCellValueAsString(headerCell);
            }

            // Read data rows
            for (int i = startRow + 1; i <= endRow; i++) {
                Row currentRow = sheet.getRow(i);
                Map<String, String> rowData = new HashMap<>();

                for (int j = 0; j < totalColumns; j++) {
                    Cell dataCell = currentRow != null ? currentRow.getCell(startCol + j) : null;
                    String cellValue = getCellValueAsString(dataCell);
                    rowData.put(headers[j], cellValue);
                }

                data[i - startRow - 1][0] = rowData;
            }

            logger.info("Successfully read {} rows from Excel file", totalRows - 1);
            return data;

        } catch (IOException e) {
            logger.error("Failed to read Excel file: " + filePath, e);
            throw new AutomationException("Failed to read Excel data", e);
        }
    }

    /**
     * Read CSV data from specified file
     */
    public static Object[][] readCsvData(String filePath) {
        logger.info("Reading CSV data from: {}", filePath);

        try (CSVReader csvReader = new CSVReader(new FileReader(filePath))) {

            List<String[]> allData = csvReader.readAll();
            if (allData.isEmpty()) {
                throw new AutomationException("No data found in CSV file: " + filePath);
            }

            String[] headers = allData.get(0);
            Object[][] data = new Object[allData.size() - 1][1];

            for (int i = 1; i < allData.size(); i++) {
                String[] row = allData.get(i);
                Map<String, String> rowData = new HashMap<>();

                for (int j = 0; j < headers.length && j < row.length; j++) {
                    rowData.put(headers[j], row[j]);
                }

                data[i - 1][0] = rowData;
            }

            logger.info("Successfully read {} rows from CSV file", allData.size() - 1);
            return data;

        } catch (IOException | CsvException e) {
            logger.error("Failed to read CSV file: " + filePath, e);
            throw new AutomationException("Failed to read CSV data", e);
        }
    }

    /**
     * Read JSON data from specified file
     */
    public static Object[][] readJsonData(String filePath) {
        logger.info("Reading JSON data from: {}", filePath);

        try {
            JsonNode rootNode = objectMapper.readTree(new java.io.File(filePath));

            if (!rootNode.isArray()) {
                throw new AutomationException("JSON file must contain an array of test data objects");
            }

            Object[][] data = new Object[rootNode.size()][1];

            for (int i = 0; i < rootNode.size(); i++) {
                JsonNode testData = rootNode.get(i);
                Map<String, Object> rowData = objectMapper.convertValue(testData, Map.class);
                data[i][0] = rowData;
            }

            logger.info("Successfully read {} test data objects from JSON file", rootNode.size());
            return data;

        } catch (IOException e) {
            logger.error("Failed to read JSON file: " + filePath, e);
            throw new AutomationException("Failed to read JSON data", e);
        }
    }

    /**
     * Custom data provider for specific Excel file and sheet
     */
    public static Object[][] getCustomExcelData(String filePath, String sheetName) {
        return readExcelData(filePath, sheetName);
    }

    /**
     * Custom data provider for specific CSV file
     */
    public static Object[][] getCustomCsvData(String filePath) {
        return readCsvData(filePath);
    }

    /**
     * Custom data provider for specific JSON file
     */
    public static Object[][] getCustomJsonData(String filePath) {
        return readJsonData(filePath);
    }

    /**
     * Filter data based on specific criteria
     */
    public static Object[][] filterData(Object[][] originalData, String columnName, String expectedValue) {
        logger.info("Filtering data where {} = {}", columnName, expectedValue);

        List<Object[]> filteredData = new ArrayList<>();

        for (Object[] row : originalData) {
            @SuppressWarnings("unchecked")
            Map<String, Object> rowData = (Map<String, Object>) row[0];

            if (rowData.containsKey(columnName) &&
                    expectedValue.equals(String.valueOf(rowData.get(columnName)))) {
                filteredData.add(row);
            }
        }

        logger.info("Filtered data contains {} rows", filteredData.size());
        return filteredData.toArray(new Object[0][]);
    }

    /**
     * Get data by test method name (useful for method-specific data)
     */
    public static Object[][] getDataByTestMethod(Object[][] originalData, String testMethodName) {
        return filterData(originalData, "testMethod", testMethodName);
    }

    /**
     * Convert cell value to string
     */
    private static String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf((long) cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

    /**
     * Validate data structure for required columns
     */
    public static boolean validateDataStructure(Object[][] data, String[] requiredColumns) {
        logger.info("Validating data structure for required columns: {}", Arrays.toString(requiredColumns));

        if (data.length == 0) {
            logger.error("Data array is empty");
            return false;
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> firstRow = (Map<String, Object>) data[0][0];

        for (String column : requiredColumns) {
            if (!firstRow.containsKey(column)) {
                logger.error("Required column '{}' not found in data", column);
                return false;
            }
        }

        logger.info("Data structure validation passed");
        return true;
    }

    /**
     * Get unique values from a specific column
     */
    public static Set<String> getUniqueValues(Object[][] data, String columnName) {
        Set<String> uniqueValues = new HashSet<>();

        for (Object[] row : data) {
            @SuppressWarnings("unchecked")
            Map<String, Object> rowData = (Map<String, Object>) row[0];

            if (rowData.containsKey(columnName)) {
                uniqueValues.add(String.valueOf(rowData.get(columnName)));
            }
        }

        logger.debug("Found {} unique values for column '{}'", uniqueValues.size(), columnName);
        return uniqueValues;
    }

    /**
     * Get data count by column value
     */
    public static Map<String, Integer> getDataCountByValue(Object[][] data, String columnName) {
        Map<String, Integer> countMap = new HashMap<>();

        for (Object[] row : data) {
            @SuppressWarnings("unchecked")
            Map<String, Object> rowData = (Map<String, Object>) row[0];

            if (rowData.containsKey(columnName)) {
                String value = String.valueOf(rowData.get(columnName));
                countMap.put(value, countMap.getOrDefault(value, 0) + 1);
            }
        }

        logger.debug("Data count by value for column '{}': {}", columnName, countMap);
        return countMap;
    }
}