package kr.or.kprc.local.board.dto;

/** 지역 카드 한 건. br은 지회 코드, img는 이미지 주소. */
public record LocalCard(String br, String title, String date, String img) {
}
