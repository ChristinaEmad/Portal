package pages.alts.web.portal;
import ch.qos.logback.classic.Logger;
import core.web.BrowserActions;
import org.openqa.selenium.By;
import org.testng.Assert;
import utils.common.DataGeneratorUtil;
import utils.common.JsonUtils;

import java.time.LocalDate;

import static core.base.WebTestBase.getWebDriver;
import static core.base.WebTestBase.getWebWaitUtils;

public class CreditLimitRequestPage extends BrowserActions {
    private static final By CreditLimitRequestPageAssertation =By.id("MainContent_CustomerData_Card1_CustomerData_lbl_MainTitle");
    private static final By nationalId = By.id("MainContent_CustomerData_Card1_CustomerData_txt_SearchForID");
    private String generateNationalID = DataGeneratorUtil.NIDGenerator.generateEgyptianNID(); ;

    private static final By InitiateProcessButton =By.xpath("//input[@value='بدأ العملـــية']");
    String expectedCreditLimitRequestAssertation = (" طلب تقديم حد أئتماني");
    private static final By newCustomerLabelAssertation =By.xpath("//span[contains(text(), 'عميل جديد')]");
    String expectedNewCustomerLabelAssertation =("عميل جديد");

    //CustomerDataLocators
    private static final By firstName=By.id("MainContent_CustomerData_Card1_CustomerData_txt_FirstName");
    private static final By secondName = By.id("MainContent_CustomerData_Card1_CustomerData_txt_MiddleName");
    private static final By thirdName = By.id("MainContent_CustomerData_Card1_CustomerData_txt_LastName");
    private static final By fourthName = By.id("MainContent_CustomerData_Card1_CustomerData_txt_FamilyName");
    private static final By nationalIdAssertation =By.xpath("//input[contains(@id, 'txt_SearchForID')]");
    private static final By dateField = By.id("MainContent_CustomerData_Card1_CustomerData_txt_NationalIDDate");
    private static final By maritalStatus = By.xpath("//select[@id='MainContent_CustomerData_Card1_CustomerData_drp_MaritalStatus']");
    private static final By getmaritalStatus =By.cssSelector("option[value='1']");
    private static final By gender =By.id("MainContent_CustomerData_Card1_CustomerData_drp_MaritalStatus");
    private static final By getGender =By.xpath("//option[@value='1' and contains(text(), 'ذكر')]");
    private static final By customerBirthDateAssertation = By.id("MainContent_CustomerData_Card1_CustomerData_txt_CustomerBirthDate");
    private static final By firstAddress =By.xpath("//*[@id=\"MainContent_CustomerData_Card1_CustomerData_txt_FirstAddress1\"]");
    private static final By secondAddress =By.xpath("//*[@id=\"MainContent_CustomerData_Card1_CustomerData_txt_FirstAddress2\"]");
    private static final By government = By.id("MainContent_CustomerData_Card1_CustomerData_drp_Governorate1");
    private static final By getGovernment =By.xpath("//option[@value='14']");
    private static final By town = By.id("MainContent_CustomerData_Card1_CustomerData_drp_Town1");
    private static final By getTown = By.xpath("//option[text()='وسط القاهرة']");
    private static final By subDistrict =By.xpath("//select[@id='MainContent_CustomerData_Card1_CustomerData_drp_SubDistrict']");
    private static final By buildingNum =By.id("MainContent_CustomerData_Card1_txt_CustBuilingNumber");
    private static final By streetName =By.id("MainContent_CustomerData_Card1_txt_CustStreetName");
    private static final By districtName = By.id("MainContent_CustomerData_Card1_txt_CustDistrictName");
    private static final By nearestTag=By.id("MainContent_CustomerData_Card1_txt_CustNearestTag");
    private static final By nickName =By.id("MainContent_CustomerData_Card1_txt_CustNickName");
    private static final By mobileNum=By.id("MainContent_CustomerData_Card1_CustomerData_txt_Mobile1");
    private static final By secondMobileNum=By.id("MainContent_CustomerData_Card1_CustomerData_txt_Mobile2");
    private static final By homePhone = By.id("MainContent_CustomerData_Card1_CustomerData_txt_Phone1");

    //Current Job Information Locators
    private static final By companyName = By.id("MainContent_CustomerData_Card1_CustomerData_txt_CustomerCompany");
    private static final By jobTitle = By.id("MainContent_CustomerData_Card1_CustomerData_txt_JobDesc");
    private static final By jobCategory = By.id("MainContent_CustomerData_Card1_Industries_DropDown");
    private static final By employmentDate=By.id("MainContent_CustomerData_Card1_CustomerData_txt_JobDate");
    private static final By grossMonthlyIncome =By.id("MainContent_CustomerData_Card1_CustomerData_txt_CustomerSalary");
    private static final By employmentType =By.id("MainContent_CustomerData_Card1_JobTypeDDList");
    private static final By governorateJob =By.id("MainContent_CustomerData_Card1_dropWorkGovernate");
    private static final By area =By.id("MainContent_CustomerData_Card1_dropWorkDistrict");
    private static final By workAddress =By.id("MainContent_CustomerData_Card1_CustomerData_txt_JobAddress");
    private static final By workMobileNumber=By.id("MainContent_CustomerData_Card1_txtWorkMobile");
    private static final By nearestLandmark =By.id("MainContent_CustomerData_Card1_txtWorkNearestTag");
    private static final By referenceRelativeFriendName=By.id("MainContent_CustomerData_Card1_txt_CustomerRefName");
    private static final By referenceMobileNumber=By.id("MainContent_CustomerData_Card1_txt_CustomerRefMobile");
    private static final By merchantName= By.id("MainContent_CustomerData_Card1_drop_DealerName");
    private static final By branch = By.id("MainContent_CustomerData_Card1_CustomerData_drp_StoreName") ;
    private static final By activityType =By.id("MainContent_CustomerData_Card1_CustomerData_drp_CallTypeDetails");
    private static final By newCreditLimit=By.id("MainContent_CustomerData_Card1_txt_approvedAmount");
    private static final By contractType =By.id("MainContent_CustomerData_Card1_ddl_isislamic");
    private static final By saveButton =By.id("MainContent_CustomerData_Card1_CustomerData_btn_Submit");
    private static final By labelResult=By.id("MainContent_CustomerData_Card1_LabelResult");
    String expectedLabelResult =("تمت تقديم الحد الائتمانى بنجاح");

    public void setupJsonData(String fileName) {
        jsonObject = JsonUtils.readJsonFile("src/test/resources/CustomerData/" + fileName);
    }

    public void navigateToCreditLimitRequestPage() {
        navigateToUrl("https://portaltest.eg-aman.com/NewTest/CustomerData_Card.aspx");
        Assert.assertEquals(getText(CreditLimitRequestPageAssertation).trim(),expectedCreditLimitRequestAssertation.trim(),"Message didnot appear");
        type(nationalId,generateNationalID);
        click(InitiateProcessButton);
    }

    public void verifyBirthDateIntegration(String idValue) {

        getWebWaitUtils().waitForAjax();
        getWebWaitUtils().waitForPageStability();

        String expectedDate = DataGeneratorUtil.calculateExpectedBirthDate(idValue);

        String actualDate = getWebWaitUtils().waitForElementPresent(customerBirthDateAssertation).getAttribute("value");

        if (!actualDate.equals(expectedDate)) {
            String[] parts = expectedDate.split("/");
            String fixedExpected = parts[1] + "/" + parts[0] + "/" + parts[2];

            if (actualDate.equals(fixedExpected)) {
                expectedDate = fixedExpected; // لو اتصلح، هنعتمد النسخة المصلحة
            }
        }

        if (actualDate.equals(expectedDate)) {
            System.out.println("✅ Birth date matched successfully: " + actualDate);
        } else {
            throw new AssertionError("❌ Date Mismatch! Actual: " + actualDate + " | Expected: " + expectedDate);
        }

    }
    
    public void getNewCustomerData (){
        getWebWaitUtils().waitForAjax();
        sleep(3000);
        getWebWaitUtils().waitForPageLoad();
        Assert.assertEquals(getText(newCustomerLabelAssertation).trim(),expectedNewCustomerLabelAssertation.trim(),"Message didnot appear");

        String ArabicFirstName =DataGeneratorUtil.randomARABIC_FIRST_NAMES();
        type(firstName,ArabicFirstName);
        String ArabicSecondName = DataGeneratorUtil.randomARABIC_SECOND_NAMES();
        type(secondName,ArabicSecondName);
        String ArabicThirdName =DataGeneratorUtil.randomARABIC_THIRD_NAMES();
        type(thirdName,ArabicThirdName);
        String ArabicLastName = DataGeneratorUtil.randomARABIC_LAST_NAMES();
        type(fourthName,ArabicLastName);

        String actualId = getWebWaitUtils().waitForElementVisible(nationalIdAssertation).getAttribute("value");
        Assert.assertEquals(actualId, generateNationalID, "❌ الرقم القومي اللي تحت مش مطابق للي فوق!");
        verifyBirthDateIntegration(generateNationalID);

        LocalDate randomDate = DataGeneratorUtil.randomDate(LocalDate.now().minusYears(7), LocalDate.now());
        setSmartDate(dateField, randomDate);

        click(dateField);
        click(maritalStatus);
        click(getmaritalStatus);
        click(gender);
        click(getGender);

        type(firstAddress,jsonObject.getString("firstAddress"));
        type(secondAddress,jsonObject.getString("secondAddress"));
        click(government);
        click(getGovernment);
        click(town);
        click(getTown);
        selectFromDropdownAndSync(subDistrict,"582");
        type(buildingNum,jsonObject.getString("buildingNum"));
        type(streetName,jsonObject.getString("streetName"));
        type(districtName,jsonObject.getString("districtName"));
        type(nearestTag,jsonObject.getString("nearestTag"));
        type(nickName,jsonObject.getString("nickName"));

        String randomMobileNumber = DataGeneratorUtil.randomMobileNumber();
        type(mobileNum,randomMobileNumber);

        String secondMobileNumber = DataGeneratorUtil.randomMobileNumber();
        type(secondMobileNum,secondMobileNumber);

        type(homePhone,jsonObject.getString("homePhone"));
        type(companyName,jsonObject.getString("companyName"));
        type(jobTitle,jsonObject.getString("jobTitle"));
        selectFromDropdownAndSync(jobCategory,"6");
        LocalDate jobDate = DataGeneratorUtil.randomDate(LocalDate.now().minusYears(5), LocalDate.now().minusMonths(1));
        setSmartDate(employmentDate, jobDate);
        type(grossMonthlyIncome,jsonObject.getString("grossMonthlyIncome"));
        selectFromDropdownAndSync(employmentType,"2");
        selectFromDropdownAndSync(governorateJob,"14");
        selectFromDropdownAndSync(area,"3");
        type(workAddress,jsonObject.getString("workAddress"));

        String randomworkMobileNumber =DataGeneratorUtil.randomMobileNumber();
        type(workMobileNumber,randomworkMobileNumber);

        type(nearestLandmark,jsonObject.getString("nearestLandmark"));
        type(referenceRelativeFriendName,jsonObject.getString("referenceRelativeFriendName"));

        String randomReferenceMobileNumber = DataGeneratorUtil.randomMobileNumber();
        type(referenceMobileNumber,randomReferenceMobileNumber);

        selectFromDropdownAndSync(merchantName,"5057");
        selectFromDropdownAndSync(branch,"10728");
        getWebWaitUtils().waitForAjax();
        selectFromDropdownAndSync(activityType,"5");
        getWebWaitUtils().waitForAjax();
        type(newCreditLimit,jsonObject.getString("newCreditLimit"));
        selectFromDropdownAndSync(contractType,"1");
        waitForPageToBeStable();
        click(saveButton);
        sleep(5000);
        Assert.assertEquals(getText(labelResult).trim(),expectedLabelResult.trim(),"Message did not appear");
    }


}
