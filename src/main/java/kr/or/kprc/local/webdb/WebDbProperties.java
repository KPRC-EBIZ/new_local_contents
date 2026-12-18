package kr.or.kprc.local.webdb;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** WEB DB 접속 설정 (kprc.web-db). */
@ConfigurationProperties(prefix = "kprc.web-db")
public class WebDbProperties {

    /** 사용 여부. true여도 url·username이 있어야 실제 조회한다. */
    private boolean enabled;
    /** JDBC URL. */
    private String url = "";
    /** 접속 계정. 기본값은 WEB. */
    private String username = "WEB";
    /** 접속 비밀번호. */
    private String password = "";
    /** 본문 상대 이미지 경로 앞에 붙일 ERP 공개 주소. */
    private String erpPublicUrl = "http://localhost:5050";

    /** 사용 여부. */
    public boolean isEnabled() {
        return enabled;
    }

    /** 사용 여부를 설정한다. */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /** JDBC URL. */
    public String getUrl() {
        return url;
    }

    /** JDBC URL. null이면 빈 문자열, 앞뒤 공백은 제거한다. */
    public void setUrl(String url) {
        this.url = url == null ? "" : url.trim();
    }

    /** 접속 계정. */
    public String getUsername() {
        return username;
    }

    /** 접속 계정. null이면 빈 문자열, 앞뒤 공백은 제거한다. */
    public void setUsername(String username) {
        this.username = username == null ? "" : username.trim();
    }

    /** 접속 비밀번호. */
    public String getPassword() {
        return password;
    }

    /** 접속 비밀번호. null이면 빈 문자열. */
    public void setPassword(String password) {
        this.password = password == null ? "" : password;
    }

    /** ERP 공개 주소. */
    public String getErpPublicUrl() {
        return erpPublicUrl;
    }

    /** ERP 공개 주소. 끝의 슬래시는 제거한다. */
    public void setErpPublicUrl(String erpPublicUrl) {
        this.erpPublicUrl = trimSlash(erpPublicUrl);
    }

    /** 사용 설정이고 url·username이 있는지. */
    public boolean isConfigured() {
        return enabled && !getUrl().isBlank() && !getUsername().isBlank();
    }

    /** 끝 슬래시를 반복해서 제거한다. null이면 빈 문자열. */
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
