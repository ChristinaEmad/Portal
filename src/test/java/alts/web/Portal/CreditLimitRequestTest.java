package alts.web.Portal;

import core.base.WebTestBase;
import org.testng.annotations.Test;

public class CreditLimitRequestTest extends WebTestBase {


    @Test  (description = "CreditLimitRequest" , groups = "Abacus" )
    public void CreditLimitRequest(){
        loginPage().navigateToLogin(getUserEmail(),getUserPassword());
        CreditLimitRequestPage().navigateToCreditLimitRequestPage();
        getWebWaitUtils().waitForPageLoad();
        CreditLimitRequestPage().setupJsonData("CustomerData.json");
        CreditLimitRequestPage().getNewCustomerData();




    }
}
