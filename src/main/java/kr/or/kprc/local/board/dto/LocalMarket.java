package kr.or.kprc.local.board.dto;

/** 게시된 시황·AI 분석·관련 뉴스 한 건. html은 정제된 본문이다. */
public record LocalMarket(String branch, String itemId, String title, String html) {
}
