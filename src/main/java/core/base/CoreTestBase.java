package core.base;

import org.slf4j.Logger;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeGroups;
import org.testng.annotations.BeforeSuite;
import org.testng.asserts.SoftAssert;
import utils.common.LoggerUtils;
import utils.common.ProjectManager;
import utils.common.ProjectManager.ProjectType;

/**
 * Core test base with common functionality for all test types
 */
public class CoreTestBase {
    protected static final Logger logger = LoggerUtils.getLogger(CoreTestBase.class);
    protected static final ThreadLocal<ProjectManager> projectManager = ThreadLocal.withInitial(ProjectManager::new);
    private static final ThreadLocal<SoftAssert> softAssert = new ThreadLocal<>();

    public static SoftAssert getSoftAssert() {
        return softAssert.get();
    }

    public static void setSoftAssert(SoftAssert softAssert1) {
        softAssert.set(softAssert1);
    }

    @BeforeSuite(alwaysRun = true)
    public void globalSetup() {
        logger.info("Starting test execution");
    }

    @AfterSuite(alwaysRun = true)
    public void globalTearDown() {
        logger.info("Completing test execution");
    }

    @BeforeGroups(groups = "marketplace")
    public void setupMarketplaceProject() {
        logger.info("Setting up MARKETPLACE project for test group");
        setProject(ProjectType.MARKETPLACE);
    }
    @BeforeGroups(groups = "Abacus")
    public void setupAbacusProject() {
        logger.info("Setting up ABACUS project for test group");
        setProject(ProjectType.ABACUS);
    }

    public static ProjectManager getProjectManager() {
        return projectManager.get();
    }

    protected void setProject(ProjectType projectType) {
        getProjectManager().setCurrentProject(projectType);
    }

/* <<<<<<<<<<<<<<  ✨ Windsurf Command ⭐ >>>>>>>>>>>>>>>> */
    /**
     * Get the current project type
     * @return The current project type

/* <<<<<<<<<<  199e5e78-f54d-4730-bd45-7cfd0f1f8a88  >>>>>>>>>>> */
    protected ProjectType getCurrentProject() {
        return getProjectManager().getCurrentProject();
    }

    public static String getProjectBaseUrl() {
        return getProjectManager().getProjectBaseUrl();
    }

    protected String getUserEmail() {
        return getProjectManager().getProjectCredentials().getUserEmail();
    }

    protected String getUserPassword() {
        return getProjectManager().getProjectCredentials().getUserPassword();
    }

    protected String getAdminEmail() {
        return getProjectManager().getProjectCredentials().getAdminEmail();
    }

    protected String getAdminPassword() {
        return getProjectManager().getProjectCredentials().getAdminPassword();
    }

    public void cleanSoftAssert() {
        if (getSoftAssert() != null) {
            softAssert.remove();
        }
    }


} 