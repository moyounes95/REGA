package orga.rega.tests;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import orga.rega.core.DriverManager;
import orga.rega.utils.ExcelConfigReader;
import orga.rega.utils.TestDataReader;

import java.util.Map;

public class BaseTest {

    protected WebDriver driver;

    // Excel config
    protected ExcelConfigReader config;
    protected TestDataReader reader;

    // URLs only
    protected Map<String, String> urls;

    @BeforeMethod
    public void setUp() {
        DriverManager.initDriver();
        driver = DriverManager.getDriver();

        // load excel ONCE per test run
        reader = new TestDataReader("/test-config.xlsx");
        config = new ExcelConfigReader("/test-config.xlsx");

        urls = reader.getUrls();

        System.out.println("URLs loaded = " + urls);
        System.out.println("Config = " + config.asMap());
    }

    @AfterMethod
    public void tearDown() {
        DriverManager.quitDriver();
    }
}
