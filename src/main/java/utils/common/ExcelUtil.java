package utils.common;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Utility class for Excel operations using Apache POI
 * Provides methods for reading, writing, and manipulating Excel files
 */
public class ExcelUtil {
    private static final Logger log = LoggerUtils.getLogger(ExcelUtil.class);
    
    private ExcelUtil() {
        // Utility class, no instantiation
    }
    
    /**
     * Read Excel file and convert each row to a map (column name -> cell value)
     * @param filePath Path to Excel file
     * @param sheetName Sheet name to read (uses first sheet if null)
     * @return List of maps, each representing a row
     */
    public static List<Map<String, String>> readExcelToMapList(String filePath, String sheetName) {
        log.info("Reading Excel file: {}, sheet: {}", filePath, sheetName != null ? sheetName : "first");
        
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = WorkbookFactory.create(fis)) {
            
            Sheet sheet = sheetName != null ? workbook.getSheet(sheetName) : workbook.getSheetAt(0);
            if (sheet == null) {
                throw new IllegalArgumentException("Sheet not found: " + sheetName);
            }
            
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new IllegalArgumentException("No header row found in sheet");
            }
            
            // Read header row to use as keys
            List<String> headers = new ArrayList<>();
            for (Cell cell : headerRow) {
                headers.add(getCellValueAsString(cell));
            }
            
            List<Map<String, String>> resultList = new ArrayList<>();
            
            // Read data rows
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                Map<String, String> rowMap = new HashMap<>();
                for (int j = 0; j < headers.size(); j++) {
                    Cell cell = row.getCell(j, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    rowMap.put(headers.get(j), getCellValueAsString(cell));
                }
                resultList.add(rowMap);
            }
            
            log.info("Successfully read {} rows from Excel file", resultList.size());
            return resultList;
            
        } catch (IOException e) {
            log.error("Error reading Excel file: {}", e.getMessage());
            throw new RuntimeException("Failed to read Excel file", e);
        }
    }
    
    /**
     * Read Excel file and convert to list of objects
     * @param filePath Path to Excel file
     * @param sheetName Sheet name to read (uses first sheet if null)
     * @param mapper Function to map row data (as map) to an object
     * @param <T> Type of objects to create
     * @return List of objects
     */
    public static <T> List<T> readExcelToObjectList(String filePath, String sheetName, 
                                                   Function<Map<String, String>, T> mapper) {
        List<Map<String, String>> dataMap = readExcelToMapList(filePath, sheetName);
        
        List<T> resultList = new ArrayList<>();
        for (Map<String, String> row : dataMap) {
            T object = mapper.apply(row);
            if (object != null) {
                resultList.add(object);
            }
        }
        
        log.info("Mapped {} rows to objects", resultList.size());
        return resultList;
    }
    
    /**
     * Write data to Excel file
     * @param data List of maps (column name -> cell value) to write
     * @param filePath Path to output Excel file
     * @param sheetName Sheet name (defaults to "Sheet1" if null)
     */
    public static void writeMapListToExcel(List<Map<String, String>> data, String filePath, String sheetName) {
        if (data == null || data.isEmpty()) {
            log.warn("No data to write to Excel file");
            return;
        }
        
        String finalSheetName = sheetName != null ? sheetName : "Sheet1";
        log.info("Writing {} rows to Excel file: {}, sheet: {}", data.size(), filePath, finalSheetName);
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(finalSheetName);
            
            // Create styles
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            
            // Create header row
            Row headerRow = sheet.createRow(0);
            List<String> headers = new ArrayList<>(data.get(0).keySet());
            
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers.get(i));
                cell.setCellStyle(headerStyle);
            }
            
            // Create data rows
            for (int i = 0; i < data.size(); i++) {
                Row row = sheet.createRow(i + 1);
                Map<String, String> rowData = data.get(i);
                
                for (int j = 0; j < headers.size(); j++) {
                    Cell cell = row.createCell(j);
                    String value = rowData.get(headers.get(j));
                    cell.setCellValue(value != null ? value : "");
                }
            }
            
            // Auto-size columns
            for (int i = 0; i < headers.size(); i++) {
                sheet.autoSizeColumn(i);
            }
            
            // Ensure parent directory exists
            Files.createDirectories(Paths.get(filePath).getParent());
            
            // Write to file
            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }
            
            log.info("Successfully wrote data to Excel file: {}", filePath);
            
        } catch (IOException e) {
            log.error("Error writing Excel file: {}", e.getMessage());
            throw new RuntimeException("Failed to write Excel file", e);
        }
    }
    
    /**
     * Get cell value as string, handling different cell types
     * @param cell Excel cell
     * @return String representation of cell value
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
                    return cell.getLocalDateTimeCellValue().toString();
                } else {
                    // Avoid scientific notation and trailing zeros
                    double value = cell.getNumericCellValue();
                    if (value == Math.floor(value)) {
                        return String.valueOf((long) value);
                    }
                    return String.valueOf(value);
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue();
                } catch (Exception e) {
                    try {
                        return String.valueOf(cell.getNumericCellValue());
                    } catch (Exception ex) {
                        return cell.getCellFormula();
                    }
                }
            default:
                return "";
        }
    }
    
    /**
     * Create a new Excel workbook
     * @return New workbook instance
     */
    public static Workbook createWorkbook() {
        return new XSSFWorkbook();
    }
    
    /**
     * Save workbook to file
     * @param workbook Workbook to save
     * @param filePath Path to save the file
     */
    public static void saveWorkbook(Workbook workbook, String filePath) {
        try {
            // Ensure parent directory exists
            Files.createDirectories(Paths.get(filePath).getParent());
            
            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }
            
            log.info("Successfully saved workbook to file: {}", filePath);
            
        } catch (IOException e) {
            log.error("Error saving workbook: {}", e.getMessage());
            throw new RuntimeException("Failed to save workbook", e);
        }
    }
} 