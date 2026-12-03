package kr.or.kprc.local.notice.provider;

import java.util.List;
import kr.or.kprc.local.notice.dto.NoticeItem;

public interface NoticeDataProvider {
    List<NoticeItem> findAll();
}
