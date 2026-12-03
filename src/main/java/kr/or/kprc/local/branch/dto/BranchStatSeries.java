package kr.or.kprc.local.branch.dto;

import java.util.List;

public record BranchStatSeries(String branchId, String key, String status, List<BranchStatPoint> points) {
}
