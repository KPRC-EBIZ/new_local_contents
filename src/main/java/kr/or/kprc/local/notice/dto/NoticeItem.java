package kr.or.kprc.local.notice.dto;

/** 지역 공지 한 건. br은 지회 코드, image는 첨부 이미지 주소. */
public record NoticeItem(String br, String title, String date, String image) {
}
