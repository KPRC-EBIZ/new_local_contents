package kr.or.kprc.local.branch.provider;

import java.util.List;
import kr.or.kprc.local.branch.dto.BranchStatSeries;

public interface BranchStatProvider {
    List<BranchStatSeries> series();
}
