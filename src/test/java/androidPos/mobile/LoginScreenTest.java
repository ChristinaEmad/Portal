package androidPos.mobile;

import core.base.MobileTestBase;
import org.testng.annotations.Test;

public class LoginScreenTest extends MobileTestBase {

    //link: Jira
    @Test(description = "login by valid creds", groups= {"androidPOS","regression"})
    public void loginTest(){
        LoginScreen().navigateToLogin();


        //SearchForProducts("toy")   pressEnter, check that the new products page is loaded




    }


}
