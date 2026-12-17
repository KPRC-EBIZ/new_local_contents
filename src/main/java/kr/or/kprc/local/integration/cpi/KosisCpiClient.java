package kr.or.kprc.local.integration.cpi;

import java.net.URI;
import kr.or.kprc.local.integration.daejeon.PublicDataHttp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class KosisCpiClient {

    private static final Logger log = LoggerFactory.getLogger(KosisCpiClient.class);

    private final KosisCpiProperties properties;
    private final RestClient client;

    public KosisCpiClient(KosisCpiProperties properties) {
        this.properties = properties;
        this.client = PublicDataHttp.client(properties.getTimeout());
    }

    public String fetch() {
        URI uri = KosisCpiUrls.screenUri(properties.getListUrl(), properties.getApiKey());
        log.info("KOSIS 소비자물가 조회: {}", KosisCpiUrls.redacted(uri));
        String body = client.get().uri(uri).retrieve().body(String.class);
        if (body == null || body.isBlank()) {
            throw new IllegalStateException("KOSIS 응답이 비어 있습니다.");
        }
        return body;
    }
}
