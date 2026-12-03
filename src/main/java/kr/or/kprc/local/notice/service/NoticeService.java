package kr.or.kprc.local.notice.service;

import java.util.List;
import java.util.Optional;
import kr.or.kprc.local.notice.dto.NoticeItem;
import kr.or.kprc.local.notice.provider.NoticeDataProvider;
import org.springframework.stereotype.Service;

@Service
public class NoticeService {

    private final NoticeDataProvider notices;

    public NoticeService(NoticeDataProvider notices) {
        this.notices = notices;
    }

    public List<NoticeItem> findAll() {
        return notices.findAll();
    }

    public Optional<NoticeItem> findByIndex(int index) {
        List<NoticeItem> all = notices.findAll();
        if (index < 0 || index >= all.size()) {
            return Optional.empty();
        }
        return Optional.of(all.get(index));
    }
}
