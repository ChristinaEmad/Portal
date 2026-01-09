package alts;

import core.base.WebTestBase;
import org.testng.annotations.Test;

public class LoginpageTest extends WebTestBase {


    @Test (description = "Login with valid credentials" , groups = "Abacus" )
    public void LoginTest(){
        loginPage().navigateToLogin(getUserEmail(),getUserPassword());
    }


}
