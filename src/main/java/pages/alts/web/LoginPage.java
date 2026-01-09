package pages.alts.web;

import core.web.BrowserActions;
import org.openqa.selenium.By;
import org.testng.Assert;


public class LoginPage extends BrowserActions {
    private static final By USERNAME_FIELD = By.xpath("//input[@id='LoginUser_UserName']");
    private static final By PASSWORD_FIELD = By.xpath("//input[@id='LoginUser_Password']");
    private static final By LOGIN_BUTTON = By.id("LoginUser_LoginButton");
    private static final By loginPageAssertion = By.xpath("//a[contains(text(), 'Forgot Password?')]");
    String expextedloginPageAssertion =(" Forgot Password? ");
    private static final By homePageAssertion = By.xpath("//*[@data-modal='vote-modal']");
    String expectedhomePageAssertion =("شارك برأيك");




    public void navigateToLogin(String username, String password) {
        navigateToUrl("https://portaltest.eg-aman.com/NewTest/Login.aspx");
       Assert.assertEquals(getText(loginPageAssertion).trim(),expextedloginPageAssertion.trim(),"Link not appear");
        type(USERNAME_FIELD, username);
         type(PASSWORD_FIELD, password);
         click(LOGIN_BUTTON);
        Assert.assertEquals(getText(homePageAssertion),expectedhomePageAssertion,"The homepage didnot appear");
    }
}



