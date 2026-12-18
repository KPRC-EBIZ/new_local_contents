package kr.or.kprc.local.pricedb;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** kprc.price-db 접속 설정. enabled가 아니면 가격 DB 빈을 만들지 않는다. */
@ConfigurationProperties(prefix = "kprc.price-db")
public class PriceDbProperties {

    /** true면 가격 DB 빈을 등록한다. */
    private boolean enabled;
    /** Oracle JDBC URL */
    private String url = "";
    /** 접속 계정. 기본 PRICE */
    private String username = "PRICE";
    private String password = "";

    /** 가격 DB 사용 여부 */
    public boolean isEnabled() {
        return enabled;
    }

    /** 가격 DB 사용 여부를 설정한다. */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /** JDBC URL */
    public String getUrl() {
        return url;
    }

    /** null이면 빈 문자열. 앞뒤 공백은 제거. */
    public void setUrl(String url) {
        this.url = url == null ? "" : url.trim();
    }

    /** 접속 계정 */
    public String getUsername() {
        return username;
    }

    /** null이면 빈 문자열. 앞뒤 공백은 제거. */
    public void setUsername(String username) {
        this.username = username == null ? "" : username.trim();
    }

    /** 접속 비밀번호 */
    public String getPassword() {
        return password;
    }

    /** null이면 빈 문자열. 비밀번호 공백은 유지. */
    public void setPassword(String password) {
        this.password = password == null ? "" : password;
    }

    /** enabled이고 url·username이 비어 있지 않으면 true */
    public boolean isConfigured() {
        return enabled && !getUrl().isBlank() && !getUsername().isBlank();
    }
}
