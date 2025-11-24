package orga.rega.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.InputStream;
import java.util.*;

public class TestDataReader {

    // ------------------ STORES ------------------
    private final Map<String, String> urls = new HashMap<>();
    private final Map<String, Map<String, Locator>> pageLocators = new HashMap<>();
    private final Map<String, Map<String, Object>> pageData = new HashMap<>();
    private final Map<String, TestCaseConfig> testCases = new LinkedHashMap<>();

    private final FakerGenerator faker = new FakerGenerator();

    // ------------------ MODELS ------------------
    public static class Locator {
        public final String type;
        public final String value;
        public Locator(String type, String value) { this.type = type; this.value = value; }
        public String toString() { return type + ":" + value; }
    }

    public static class TestCaseConfig {
        public final String id, testClass, testMethod;
        public final boolean run, isPre;
        public final List<String> depends;

        public TestCaseConfig(String id, String testClass, String testMethod,
                              boolean run, boolean isPre, List<String> depends) {
            this.id = id; this.testClass = testClass; this.testMethod = testMethod;
            this.run = run; this.isPre = isPre; this.depends = depends;
        }

        public String toString() {
            return id + " (run=" + run + ", pre=" + isPre + ", depends=" + depends + ")";
        }
    }

    // ------------------ CONSTRUCTOR ------------------
    public TestDataReader(String resourcePath) {
        try (InputStream is = getClass().getResourceAsStream(resourcePath);
             Workbook wb = new XSSFWorkbook(is)) {

            for (int i = 0; i < wb.getNumberOfSheets(); i++) {
                Sheet sheet = wb.getSheetAt(i);
                String name = sheet.getSheetName();

                if (name.equalsIgnoreCase("URLs"))         readURLs(sheet);
                else if (name.equalsIgnoreCase("TestCases")) readTestCases(sheet);
                else                                        readPageSheet(name, sheet);
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to load Excel: " + e.getMessage(), e);
        }
    }

    // ------------------ READ URLs ------------------
    private void readURLs(Sheet s) {
        for (Row r : s) {
            if (r.getRowNum() == 0) continue;
            String key = cell(r, 0), val = cell(r, 1);
            if (!key.isEmpty()) urls.put(key, val);
        }
    }

    // ------------------ READ TEST CASES ------------------
    private void readTestCases(Sheet s) {
        for (Row r : s) {
            if (r.getRowNum() == 0) continue;

            String id = cell(r, 0);
            if (id.isEmpty()) continue;

            testCases.put(id,
                    new TestCaseConfig(
                            id,
                            cell(r, 1),
                            cell(r, 2),
                            cell(r, 3).equalsIgnoreCase("yes"),
                            cell(r, 4).equalsIgnoreCase("yes"),
                            split(cell(r, 5))
                    )
            );
        }
    }

    // ------------------ READ PAGE (Locators + Data) ------------------
    private void readPageSheet(String pageName, Sheet s) {

        Map<String, Locator> locMap = new LinkedHashMap<>();
        Map<String, Object> dataMap = new LinkedHashMap<>();

        Row header = s.getRow(0);
        if (header == null) return;

        // Get column names
        List<String> columns = new ArrayList<>();
        for (Cell c : header) columns.add(cellString(c));

        for (int r = 1; r <= s.getLastRowNum(); r++) {
            Row row = s.getRow(r);
            if (row == null) continue;

            String element = cell(row, 0);
            if (element.isEmpty()) continue;

            // Locator: element | type | value
            String type = cell(row, 1);
            String value = cell(row, 2);
            if (!type.isEmpty()) locMap.put(element, new Locator(type, value));

            // Dynamic data columns (start from column 3)
            for (int c = 3; c < columns.size(); c++) {
                String col = columns.get(c);
                if (col == null || col.isEmpty()) continue;

                String raw = cell(row, c);
                if (raw.isEmpty()) continue;

                dataMap.put(element + ":" + col, parseValue(raw));
            }
        }

        pageLocators.put(pageName, locMap);
        pageData.put(pageName, dataMap);
    }

    // ------------------ VALUE PARSER (faker + list) ------------------
    private Object parseValue(String v) {
        if (v.contains(",")) {
            List<Object> list = new ArrayList<>();
            for (String x : v.split(",")) list.add(parseSingle(x.trim()));
            return list;
        }
        return parseSingle(v.trim());
    }

    private Object parseSingle(String v) {
        if (v.startsWith("faker:")) return faker.generate(v);
        return v;
    }

    // ------------------ HELPERS ------------------
    private String cell(Row r, int i) { return cellString(r.getCell(i)); }

    private String cellString(Cell c) {
        if (c == null) return "";
        return switch (c.getCellType()) {
            case STRING -> c.getStringCellValue().trim();
            case NUMERIC -> ("" + c.getNumericCellValue()).replace(".0", "");
            case BOOLEAN -> "" + c.getBooleanCellValue();
            default -> "";
        };
    }

    private List<String> split(String txt) {
        if (txt == null || txt.isEmpty()) return Collections.emptyList();
        return Arrays.asList(txt.split("\\s*,\\s*"));
    }

    // ------------------ PUBLIC API ------------------

    public Map<String, String> getUrls() { return urls; }

    public Map<String, Locator> getPageLocators(String page) {
        return pageLocators.getOrDefault(page, Collections.emptyMap());
    }

    public Map<String, Object> getPageData(String page) {
        return pageData.getOrDefault(page, Collections.emptyMap());
    }

    public Collection<TestCaseConfig> getTestCases() {
        return testCases.values();
    }
}
