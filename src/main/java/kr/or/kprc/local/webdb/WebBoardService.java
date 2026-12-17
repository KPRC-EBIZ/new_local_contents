package kr.or.kprc.local.webdb;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import kr.or.kprc.local.board.dto.LocalCard;
import kr.or.kprc.local.notice.dto.NoticeItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Service
public class WebBoardService {

    private static final Logger log = LoggerFactory.getLogger(WebBoardService.class);
    private static final long CACHE_MS = 3_000L;

    private final WebDbProperties properties;
    private final ObjectProvider<WebBoardRepository> repository;

    private volatile CacheEntry<List<NoticeItem>> noticeCache;
    private volatile CacheEntry<List<LocalCard>> cardCache;

    public WebBoardService(WebDbProperties properties, ObjectProvider<WebBoardRepository> repository) {
        this.properties = properties;
        this.repository = repository;
    }

    public boolean isEnabled() {
        return properties.isConfigured() && repository.getIfAvailable() != null;
    }

    public Optional<List<NoticeItem>> findNotices() {
        CacheEntry<List<NoticeItem>> cached = noticeCache;
        long now = System.currentTimeMillis();
        if (cached != null && now - cached.at < CACHE_MS) {
            return cached.value;
        }
        Optional<List<NoticeItem>> loaded = loadNotices();
        noticeCache = new CacheEntry<>(now, loaded);
        return loaded;
    }

    public Optional<List<LocalCard>> findCards() {
        CacheEntry<List<LocalCard>> cached = cardCache;
        long now = System.currentTimeMillis();
        if (cached != null && now - cached.at < CACHE_MS) {
            return cached.value;
        }
        Optional<List<LocalCard>> loaded = loadCards();
        cardCache = new CacheEntry<>(now, loaded);
        return loaded;
    }

    private Optional<List<NoticeItem>> loadNotices() {
        WebBoardRepository repo = repository.getIfAvailable();
        if (!properties.isConfigured() || repo == null) {
            return Optional.empty();
        }
        try {
            List<NoticeItem> items = new ArrayList<>();
            for (WebBoardPost post : repo.findVisible(WebBoardRepository.NOTICE_BOARD_ID)) {
                if (!WebBoardMapping.hasTitle(post.title())) {
                    continue;
                }
                items.add(new NoticeItem(
                        WebBoardMapping.branchCode(post.categoryCd()),
                        post.title().trim(),
                        WebBoardMapping.displayDate(post.displayDt(), post.createdDt()),
                        WebBoardMapping.firstImageUrl(post.body(), properties.getErpPublicUrl())
                ));
            }
            return Optional.of(List.copyOf(items));
        } catch (RuntimeException ex) {
            log.warn("WEB DB 공지 조회에 실패했습니다.", ex);
            return Optional.empty();
        }
    }

    private Optional<List<LocalCard>> loadCards() {
        WebBoardRepository repo = repository.getIfAvailable();
        if (!properties.isConfigured() || repo == null) {
            return Optional.empty();
        }
        try {
            List<LocalCard> items = new ArrayList<>();
            for (WebBoardPost post : repo.findVisible(WebBoardRepository.CARD_BOARD_ID)) {
                if (!WebBoardMapping.hasTitle(post.title())) {
                    continue;
                }
                String img = WebBoardMapping.firstImageUrl(post.body(), properties.getErpPublicUrl());
                if (img.isBlank()) {
                    continue;
                }
                items.add(new LocalCard(
                        "",
                        post.title().trim(),
                        WebBoardMapping.displayDate(post.displayDt(), post.createdDt()),
                        img));
            }
            return Optional.of(List.copyOf(items));
        } catch (RuntimeException ex) {
            log.warn("WEB DB 카드뉴스 조회에 실패했습니다.", ex);
            return Optional.empty();
        }
    }

    private record CacheEntry<T>(long at, Optional<T> value) {
    }
}
