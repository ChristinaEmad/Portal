package androidPos.mobile;

import core.mobile.MobileActions;
import org.openqa.selenium.By;

public class LoginScreen extends MobileActions {

    By locator = By.name("");

    public void navigateToLogin(){
        click(locator);
        clickBack();
    }




}
