package kr.or.kprc.local.notice.service;

import java.util.List;
import java.util.Optional;
import kr.or.kprc.local.notice.dto.NoticeItem;
import kr.or.kprc.local.notice.provider.NoticeDataProvider;
import org.springframework.stereotype.Service;

/** 공지 조회. 데이터 출처는 NoticeDataProvider에 맡긴다. */
@Service
public class NoticeService {

    private final NoticeDataProvider notices;

    /** 공지 제공자를 주입한다. */
    public NoticeService(NoticeDataProvider notices) {
        this.notices = notices;
    }

    /** 공지 전체. */
    public List<NoticeItem> findAll() {
        return notices.findAll();
    }

    /** 0부터 세는 순번의 공지. 범위 밖이면 empty. */
    public Optional<NoticeItem> findByIndex(int index) {
        List<NoticeItem> all = notices.findAll();
        if (index < 0 || index >= all.size()) {
            return Optional.empty();
        }
        return Optional.of(all.get(index));
    }
}
