package utils.common;

import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ProjectManager {
    private static final Logger log = LoggerFactory.getLogger(ProjectManager.class);
  // private ProjectType currentProject = ProjectType.MARKETPLACE;
    private ProjectType currentProject = ProjectType.ABACUS;
    public void setCurrentProject(ProjectType projectType) {
        this.currentProject = projectType;
        log.info("Set current project to: {}", projectType);
    }
    
    public ProjectType getCurrentProject() {
        return currentProject;
    }
    
    public String getProjectBaseUrl() {
        ConfigManager config = ConfigManager.getInstance();
        String configKey = currentProject.getConfigPrefix() + ".base.url";
        String baseUrl = config.getProperty("web." + configKey);
        
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            throw new RuntimeException("Project base URL not configured for project: " + currentProject);
        }
        return baseUrl;
    }
    
    public ProjectCredentials getProjectCredentials() {
        ConfigManager config = ConfigManager.getInstance();
        
        String userEmail = config.getProperty("web." + currentProject.getConfigPrefix() + ".user.email");
        String userPassword = config.getProperty("web." + currentProject.getConfigPrefix() + ".user.password");
        String adminEmail = config.getProperty("web." + currentProject.getConfigPrefix() + ".admin.email");
        String adminPassword = config.getProperty("web." + currentProject.getConfigPrefix() + ".admin.password");
        
        if (userEmail == null || userPassword == null) {
            throw new RuntimeException("User credentials not configured for project: " + currentProject);
        }
        
        return new ProjectCredentials(userEmail, userPassword, adminEmail, adminPassword);
    }

    @Getter
    public enum ProjectType {
         ABACUS("Abacus"),
         MARKETPLACE("marketplace");

        private final String configPrefix;

        ProjectType(String configPrefix) {
            this.configPrefix = configPrefix;
        }

    }

    @Getter
    public static class ProjectCredentials {
        private final String userEmail, userPassword, adminEmail, adminPassword;

        public ProjectCredentials(String userEmail, String userPassword, String adminEmail, String adminPassword) {
            this.userEmail = userEmail;
            this.userPassword = userPassword;
            this.adminEmail = adminEmail;
            this.adminPassword = adminPassword;
        }

    }
} 