package kr.or.kprc.local.branch.dto;

import java.util.List;

/** 지회 통계 한 계열. key로 화면 영역을 구분하고 status는 연동 상태. */
public record BranchStatSeries(String branchId, String key, String status, List<BranchStatPoint> points) {
}
