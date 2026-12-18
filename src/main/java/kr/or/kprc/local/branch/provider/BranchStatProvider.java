package kr.or.kprc.local.branch.provider;

import java.util.List;
import kr.or.kprc.local.branch.dto.BranchStatSeries;

/** 지회 통계 계열을 제공한다. */
public interface BranchStatProvider {
    /** 지회별 통계 계열. */
    List<BranchStatSeries> series();
}
