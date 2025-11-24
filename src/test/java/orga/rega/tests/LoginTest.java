package orga.rega.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import orga.rega.pages.LoginPage;

public class LoginTest extends BaseTest {

    @Test
    public void testLogin() {
        // open base url from URLs sheet
        driver.get(urls.get("base"));

        // page reads its own data/locators from TestDataReader
        LoginPage lp = new LoginPage(driver, reader);

        lp.enterUsername();
        lp.enterPassword();
        lp.clickLogin();

        // minimal assertion: ensure we left login page (adjust to your app)
        Assert.assertFalse(driver.getCurrentUrl().contains("/auth/login"), "Expected to leave login page");
    }
}
