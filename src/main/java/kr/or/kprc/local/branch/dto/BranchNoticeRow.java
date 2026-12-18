package kr.or.kprc.local.branch.dto;

/** 지회 입찰·공고 한 줄. amount는 금액, state는 진행 상태. */
public record BranchNoticeRow(String date, String title, String agency, String description, long amount, String state) {
}
