package kr.or.kprc.local.integration.cpi;

import java.net.URI;
import org.springframework.web.util.UriComponentsBuilder;

/** KOSIS 호출 주소. 인증키는 쿼리에만 붙이고, 로그용 문자열에서는 지운다. */
public final class KosisCpiUrls {

    /** 기본 소비자물가 표(DT_1J22003) 호출 주소. listUrl이 비면 이 값을 쓴다. */
    static final String DEFAULT_LIST = "https://kosis.kr/openapi/statisticsData.do"
            + "?method=getList&orgId=101&tblId=DT_1J22003&objL1=ALL"
            + "&itmId=ALL&prdSe=M&newEstPrdCnt=13&format=json&jsonVD=Y";

    private KosisCpiUrls() {
    }

    /** 설정 주소에 인증키를 붙인다. KOSIS 호스트와 키 존재만 허용. */
    public static URI requestUri(String listUrl, String apiKey) {
        String raw = listUrl == null || listUrl.isBlank() ? DEFAULT_LIST : listUrl.trim();
        if (raw.contains("{") || raw.contains("}")) {
            throw new IllegalArgumentException("호출 주소의 중괄호 자리표시자를 실제 값으로 바꾼 뒤 넣으세요.");
        }
        String key = apiKey == null ? "" : apiKey.trim();
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(raw);
        if (!key.isEmpty()) {
            builder.replaceQueryParam("apiKey", key);
        }
        URI uri = builder.build().toUri();
        String host = uri.getHost();
        if (!"https".equalsIgnoreCase(uri.getScheme()) || host == null
                || !(host.equals("kosis.kr") || host.endsWith(".kosis.kr"))) {
            throw new IllegalArgumentException("KOSIS 주소만 호출할 수 있습니다.");
        }
        String query = uri.getRawQuery() == null ? "" : uri.getRawQuery();
        if (!query.contains("apiKey=") || query.contains("apiKey={") || query.contains("apiKey=%7B")) {
            throw new IllegalArgumentException("KOSIS 인증키가 없습니다.");
        }
        return uri;
    }

    /** 화면은 전국·부산·울산·경남 총지수만 쓴다. 받은 주소의 지역·기간은 그 값으로 덮는다. */
    public static URI screenUri(String listUrl, String apiKey) {
        // shortcut: 생활물가·신선식품은 DT_1J22002에 없음. 표 ID가 생기면 그때 칸을 채운다.
        return UriComponentsBuilder.fromUri(requestUri(listUrl, apiKey))
                .replaceQueryParam("objL1", "T10+T12+T17+T90")
                .replaceQueryParam("objL2", "00")
                .replaceQueryParam("itmId", "T")
                .replaceQueryParam("prdSe", "M")
                .replaceQueryParam("newEstPrdCnt", "16")
                .build()
                .toUri();
    }

    /** 로그용 주소. apiKey 값은 가린다. */
    public static String redacted(URI uri) {
        String text = uri.toString();
        return text.replaceAll("(?i)(apiKey=)[^&]*", "$1***");
    }
}
