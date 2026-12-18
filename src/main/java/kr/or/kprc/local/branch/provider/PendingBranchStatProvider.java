package kr.or.kprc.local.branch.provider;

import java.util.List;
import kr.or.kprc.local.branch.dto.BranchStatPoint;
import kr.or.kprc.local.branch.dto.BranchStatSeries;
import org.springframework.stereotype.Component;

/** 통계 API 연동 전, 항목명만 있고 값은 0인 계열을 준다. */
@Component
public class PendingBranchStatProvider implements BranchStatProvider {

    /** 미연동 상태 코드. */
    private static final String PENDING = "NOT_CONNECTED";

    /** 대전·대구·광주 광고·회원 비율의 빈 통계. */
    @Override
    public List<BranchStatSeries> series() {
        return List.of(
                series("daejeon", "daejeon-ad", "건축자재", "토목자재", "소방설비·공해방지시설", "기계설비", "공통자재", "공사비", "전기통신", "기계공구", "사무·교육·관리"),
                series("daejeon", "daejeon-member", "건설업", "정부투자기관·공공법인체·각종단체", "서비스업", "입법부·사법부·행정부·외국관공서", "제조업", "교육기관", "금융기관", "도·소매업", "병원", "기타"),
                series("daegu", "daegu-ad", "건축자재", "토목자재", "기계설비", "공사비", "전기통신", "공통자재", "소방설비·공해방지시설", "기계공구", "사무·교육·관리", "적산"),
                series("daegu", "daegu-member", "건설업", "정부투자기관·공공법인·각종단체", "입법부·사법부·행정부·외국관공서", "서비스업", "제조업", "교육기관", "금융기관", "도·소매업", "병원", "기타"),
                series("gwangju", "gwangju-ads", "건축자재", "토목자재", "공통자재", "공사비", "기계설비", "소방설비/공해방지시설", "전기통신", "기계공구", "사무/교육/관리", "적산"),
                series("gwangju", "gwangju-members", "건설업", "정부투자기관·공공법인·단체", "서비스업", "입법·사법·행정·외국관공서", "제조업", "교육기관", "금융기관", "도·소매업", "기타")
        );
    }

    /** 라벨만 채우고 값은 0, 상태는 미연동인 계열을 만든다. */
    private static BranchStatSeries series(String branchId, String key, String... labels) {
        return new BranchStatSeries(branchId, key, PENDING, java.util.Arrays.stream(labels)
                .map(label -> new BranchStatPoint(label, 0))
                .toList());
    }
}
