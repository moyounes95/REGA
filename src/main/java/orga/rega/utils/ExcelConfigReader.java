package orga.rega.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class ExcelConfigReader  {

    private final Map<String, String> config = new HashMap<>();

    // resourcePath should be like "/test-config.xlsx"
    public ExcelConfigReader (String resourcePath) {
        try (InputStream is = getClass().getResourceAsStream(resourcePath);
             Workbook wb = new XSSFWorkbook(is)) {

            Sheet s = wb.getSheet("Config");
            if (s == null) return; // no config sheet, fine

            for (Row r : s) {
                if (r.getRowNum() == 0) continue; // skip header if present
                Cell k = r.getCell(0);
                Cell v = r.getCell(1);
                if (k != null && v != null) {
                    String key = cellToString(k);
                    String val = cellToString(v);
                    if (!key.isEmpty()) config.put(key, val);
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to read Excel config from: " + resourcePath, e);
        }
    }

    private String cellToString(Cell c) {
        if (c == null) return "";
        if (c.getCellType() == CellType.STRING) return c.getStringCellValue().trim();
        if (c.getCellType() == CellType.NUMERIC) {
            double d = c.getNumericCellValue();
            if (d == Math.floor(d)) return String.valueOf((long)d);
            return String.valueOf(d);
        }
        return "";
    }

    public String get(String key) { return config.get(key); }
    public String getOrDefault(String key, String def) { return config.getOrDefault(key, def); }
    public int getInt(String key, int def) {
        String v = config.get(key);
        if (v == null || v.isEmpty()) return def;
        return Integer.parseInt(v);
    }
    public boolean getBoolean(String key, boolean def) {
        String v = config.get(key);
        return v == null ? def : Boolean.parseBoolean(v);
    }
    public Map<String,String> asMap() { return config; }
}