package kr.or.kprc.local.webdb;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "kprc.web-db")
public class WebDbProperties {

    private boolean enabled;
    private String url = "";
    private String username = "WEB";
    private String password = "";
    private String erpPublicUrl = "http://localhost:5050";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url == null ? "" : url.trim();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username == null ? "" : username.trim();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password == null ? "" : password;
    }

    public String getErpPublicUrl() {
        return erpPublicUrl;
    }

    public void setErpPublicUrl(String erpPublicUrl) {
        this.erpPublicUrl = trimSlash(erpPublicUrl);
    }

    public boolean isConfigured() {
        return enabled && !getUrl().isBlank() && !getUsername().isBlank();
    }

    private static String trimSlash(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }
}
