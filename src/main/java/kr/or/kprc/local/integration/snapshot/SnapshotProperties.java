package kr.or.kprc.local.integration.snapshot;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "kprc.snapshot")
public class SnapshotProperties {

    /** 외부 JSON 스냅샷 루트. 예: ./data 또는 /var/kprc/local-data */
    private String dir = "data";

    public String getDir() {
        return dir;
    }

    public void setDir(String dir) {
        this.dir = dir;
    }
}
