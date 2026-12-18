package kr.or.kprc.local.branch.provider;

import java.util.List;
import kr.or.kprc.local.branch.dto.BranchSampleArea;
import org.springframework.stereotype.Component;

/** 연동 전 지회 화면에 보여줄 고정 샘플 영역. */
@Component
public class MockBranchSampleProvider implements BranchSampleProvider {

    /** 부산·대전·대구·광주 샘플 문구. */
    private static final List<BranchSampleArea> AREAS = List.of(
            new BranchSampleArea("busan", "market", "지금 주목할 지역 시황"),
            new BranchSampleArea("daejeon", "member", "구독·품목등재 자료 이미지"),
            new BranchSampleArea("daejeon", "ad-mix", "대분류별 광고 비율"),
            new BranchSampleArea("daejeon", "member-mix", "업종별 구독회원 비율"),
            new BranchSampleArea("daejeon", "partners", "지역우수기업 자료 이미지"),
            new BranchSampleArea("daegu", "ad", "품목수록·구독 현황"),
            new BranchSampleArea("daegu", "ad-mix", "대분류별 품목수록 비율"),
            new BranchSampleArea("daegu", "member-mix", "업종별 구독회원 비율"),
            new BranchSampleArea("daegu", "partners", "파트너 우수업체"),
            new BranchSampleArea("daegu", "local", "용역 의뢰기관 및 지역산업 키워드"),
            new BranchSampleArea("gwangju", "service", "조사 분야 아이템"),
            new BranchSampleArea("gwangju", "publication", "자료 이용 현황"),
            new BranchSampleArea("gwangju", "partners", "지역 우수 광고회원"),
            new BranchSampleArea("gwangju", "industry", "지역산업 정보"),
            new BranchSampleArea("gwangju", "news", "전시회 기록")
    );

    /** 고정 샘플 목록. */
    @Override
    public List<BranchSampleArea> areas() {
        return AREAS;
    }
}
