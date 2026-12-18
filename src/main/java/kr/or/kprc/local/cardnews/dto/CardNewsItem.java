package kr.or.kprc.local.cardnews.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * 카드뉴스 한 건. cat 분류, br 지회, sum 요약, src 출처, href 링크, flag 표시, ext 외부 링크 여부, art 본문.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CardNewsItem(
        String cat,
        String br,
        String title,
        String sum,
        String src,
        String img,
        String href,
        String flag,
        Boolean ext,
        String art) {
}
