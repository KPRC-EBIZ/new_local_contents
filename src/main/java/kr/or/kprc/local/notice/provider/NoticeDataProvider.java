package kr.or.kprc.local.notice.provider;

import java.util.List;
import kr.or.kprc.local.notice.dto.NoticeItem;

/** 지역 공지 목록을 제공하는 계약. */
public interface NoticeDataProvider {
    /** 공지 전체. */
    List<NoticeItem> findAll();
}
