package marketplace.ui.web;

import core.base.WebTestBase;
import org.testng.annotations.Test;

public class LoginPageTest extends WebTestBase {

    @Test(description = "Login with valid credentials", groups = {"marketplace","smoke"})
    public void testLogin() {

        // LoginPage().login(getUserEmail(), getAdminPassword());
        System.out.println(getUserEmail());

        getSoftAssert().assertAll();
    }

}
