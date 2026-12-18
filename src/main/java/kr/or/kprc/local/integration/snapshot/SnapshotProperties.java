package kr.or.kprc.local.integration.snapshot;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** 스냅샷 저장 위치(kprc.snapshot). */
@ConfigurationProperties(prefix = "kprc.snapshot")
public class SnapshotProperties {

    /** 외부 JSON 스냅샷 루트. 예: ./data 또는 /var/kprc/local-data */
    private String dir = "data";

    /** 스냅샷 루트 경로. */
    public String getDir() {
        return dir;
    }

    /** 스냅샷 루트 경로를 설정한다. */
    public void setDir(String dir) {
        this.dir = dir;
    }
}
