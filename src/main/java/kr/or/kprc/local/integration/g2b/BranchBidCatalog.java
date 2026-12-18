package kr.or.kprc.local.integration.g2b;

import java.util.List;
import java.util.Map;

/** 지회별 나라장터 수요기관(시·도·시군구) 정의. */
public final class BranchBidCatalog {

    private BranchBidCatalog() {
    }

    /** 수요기관 하나. code는 나라장터 기관코드, subs는 시군구. */
    public record Target(String key, String region, String top, String code, List<String> subs) {
    }

    /** 지회와 그 수요기관 목록. scope는 화면 안내 문구. */
    public record Branch(String id, String name, String scope, List<Target> targets) {
    }

    /** 지회 id → 수요기관 정의. */
    public static final Map<String, Branch> BRANCHES = Map.of(
            "daejeon", new Branch("daejeon", "대전충청지회",
                    "대전·세종·충남·충북 지자체(시·도·시군구)가 수요기관인 입찰공고",
                    List.of(
                            t("dj", "대전", "대전광역시", "6300000",
                                    List.of("동구", "중구", "서구", "유성구", "대덕구")),
                            t("sj", "세종", "세종특별자치시", "5690000", List.of()),
                            t("cn", "충남", "충청남도", "6440000", List.of(
                                    "천안시", "공주시", "보령시", "아산시", "서산시", "논산시", "계룡시", "당진시",
                                    "금산군", "부여군", "서천군", "청양군", "홍성군", "예산군", "태안군")),
                            t("cb", "충북", "충청북도", "6430000", List.of(
                                    "청주시", "충주시", "제천시", "보은군", "옥천군", "영동군", "증평군", "진천군",
                                    "괴산군", "음성군", "단양군")))),
            "busan", new Branch("busan", "부산경남지회",
                    "부산·울산·경남 지자체(시·도·시군구)가 수요기관인 입찰공고",
                    List.of(
                            t("bs", "부산", "부산광역시", "6260000", List.of(
                                    "중구", "서구", "동구", "영도구", "부산진구", "동래구", "남구", "북구",
                                    "해운대구", "사하구", "금정구", "강서구", "연제구", "수영구", "사상구", "기장군")),
                            t("us", "울산", "울산광역시", "6310000", List.of(
                                    "중구", "남구", "동구", "북구", "울주군")),
                            t("gn", "경남", "경상남도", "6480000", List.of(
                                    "창원시", "진주시", "통영시", "사천시", "김해시", "밀양시", "거제시", "양산시",
                                    "의령군", "함안군", "창녕군", "고성군", "남해군", "하동군", "산청군", "함양군",
                                    "거창군", "합천군")))),
            "daegu", new Branch("daegu", "대구경북지회",
                    "대구·경북 지자체(시·도·시군구)가 수요기관인 입찰공고",
                    List.of(
                            t("dg", "대구", "대구광역시", "6270000", List.of(
                                    "중구", "동구", "서구", "남구", "북구", "수성구", "달서구", "달성군", "군위군")),
                            t("gb", "경북", "경상북도", "6470000", List.of(
                                    "포항시", "경주시", "김천시", "안동시", "구미시", "영주시", "영천시", "상주시",
                                    "문경시", "경산시", "의성군", "청송군", "영양군", "영덕군", "청도군", "고령군",
                                    "성주군", "칠곡군", "예천군", "봉화군", "울진군", "울릉군")))),
            "gwangju", new Branch("gwangju", "광주전라지회",
                    "광주·전남·전북 지자체(시·도·시군구)가 수요기관인 입찰공고",
                    List.of(
                            t("gj", "광주", "광주광역시", "6290000", List.of(
                                    "동구", "서구", "남구", "북구", "광산구")),
                            t("jn", "전남", "전라남도", "6460000", List.of(
                                    "목포시", "여수시", "순천시", "나주시", "광양시", "담양군", "곡성군", "구례군",
                                    "고흥군", "보성군", "화순군", "장흥군", "강진군", "해남군", "영암군", "무안군",
                                    "함평군", "영광군", "장성군", "완도군", "진도군", "신안군")),
                            t("jb", "전북", "전북특별자치도", "6450000", List.of(
                                    "전주시", "군산시", "익산시", "정읍시", "남원시", "김제시", "완주군", "진안군",
                                    "무주군", "장수군", "임실군", "순창군", "고창군", "부안군")))));

    private static Target t(String key, String region, String top, String code, List<String> subs) {
        return new Target(key, region, top, code, subs);
    }

    /** 전북 구명칭(전라북도) 호환. */
    public static Match matchAgency(Branch branch, String name) {
        String n = name == null ? "" : name.trim();
        if (n.isEmpty()) {
            return null;
        }
        for (Target t : branch.targets()) {
            List<String> tops = "전북특별자치도".equals(t.top())
                    ? List.of(t.top(), "전라북도")
                    : List.of(t.top());
            for (String top : tops) {
                if (!n.equals(top) && !n.startsWith(top + " ")) {
                    continue;
                }
                String rest = n.substring(top.length()).trim();
                for (String sub : t.subs()) {
                    if (rest.equals(sub) || rest.startsWith(sub + " ")) {
                        // district는 시·군·구만. region과 합칠 때 "전북 전북 전주시"가 되지 않게 한다.
                        return new Match(t.key(), t.region(), t.top(), sub);
                    }
                }
                // 시·도 본청만 매칭된 경우 district는 비움(표시는 region만)
                return new Match(t.key(), t.region(), t.top(), "");
            }
        }
        return null;
    }

    /** 매칭 결과. district는 시군구만, 본청이면 빈 문자열. */
    public record Match(String key, String region, String top, String district) {
    }
}
