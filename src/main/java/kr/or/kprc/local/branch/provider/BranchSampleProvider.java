package kr.or.kprc.local.branch.provider;

import java.util.List;
import kr.or.kprc.local.branch.dto.BranchSampleArea;

public interface BranchSampleProvider {
    List<BranchSampleArea> areas();
}
