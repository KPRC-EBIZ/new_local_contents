package kr.or.kprc.local.cardnews.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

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
