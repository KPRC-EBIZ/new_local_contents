package kr.or.kprc.local.branch.provider;

import java.util.List;
import kr.or.kprc.local.branch.dto.BranchSampleArea;

/** 지회 샘플 영역 목록을 제공한다. */
public interface BranchSampleProvider {
    /** 지회별 샘플 영역. */
    List<BranchSampleArea> areas();
}
