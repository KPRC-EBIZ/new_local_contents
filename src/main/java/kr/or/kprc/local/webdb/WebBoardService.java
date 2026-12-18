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

/** WEB DB 공지·카드뉴스를 짧게 캐시해 화면용 목록으로 돌려준다. */
@Service
public class WebBoardService {

    private static final Logger log = LoggerFactory.getLogger(WebBoardService.class);
    /** 같은 목록을 다시 조회하지 않는 시간. */
    private static final long CACHE_MS = 3_000L;

    private final WebDbProperties properties;
    private final ObjectProvider<WebBoardRepository> repository;

    /** 공지 캐시. DB가 꺼져 있으면 empty를 담는다. */
    private volatile CacheEntry<List<NoticeItem>> noticeCache;
    /** 카드 캐시. 이미지가 없는 글은 빠진다. */
    private volatile CacheEntry<List<LocalCard>> cardCache;

    /** 설정과, 켜져 있을 때만 있는 저장소를 받는다. */
    public WebBoardService(WebDbProperties properties, ObjectProvider<WebBoardRepository> repository) {
        this.properties = properties;
        this.repository = repository;
    }

    /** DB 설정이 있고 저장소 빈이 있는지. */
    public boolean isEnabled() {
        return properties.isConfigured() && repository.getIfAvailable() != null;
    }

    /** 공지 목록. 캐시가 신선하면 재조회하지 않는다. 실패하면 empty. */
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

    /** 카드 목록. 캐시가 신선하면 재조회하지 않는다. 실패하면 empty. */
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

    /** 공지 게시판을 읽어 지회 코드·날짜·첫 이미지를 붙인다. 제목 없는 글은 뺀다. */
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

    /** 카드 게시판에서 이미지가 있는 글만 고른다. 지회 코드는 비운다. */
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

    /** 조회 시각(at)과 그 결과. empty도 캐시해 실패를 반복하지 않는다. */
    private record CacheEntry<T>(long at, Optional<T> value) {
    }
}
