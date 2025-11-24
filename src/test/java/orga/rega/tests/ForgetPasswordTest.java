package orga.rega.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import orga.rega.pages.ForgetPasswordPage;

public class ForgetPasswordTest extends BaseTest {

    @Test
    public void testForgetPassword() {
        driver.get(urls.get("base"));

        ForgetPasswordPage fg = new ForgetPasswordPage(driver, reader);

        fg.enterEmail();
        fg.clickSubmit();

        // simple assertion (replace by real check for your app)
        Assert.assertTrue(driver.getPageSource().toLowerCase().contains("check your email") ||
                        driver.getCurrentUrl().contains("check-email"),
                "Expected forgot-password confirmation");
    }
}
