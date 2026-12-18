package kr.or.kprc.local.cardnews.service;

import java.util.List;
import kr.or.kprc.local.cardnews.dto.CardNewsItem;
import kr.or.kprc.local.cardnews.provider.CardNewsDataProvider;
import org.springframework.stereotype.Service;

/** 카드뉴스 조회. 데이터 출처는 CardNewsDataProvider에 맡긴다. */
@Service
public class CardNewsService {

    private final CardNewsDataProvider cards;

    /** 카드뉴스 제공자를 주입한다. */
    public CardNewsService(CardNewsDataProvider cards) {
        this.cards = cards;
    }

    /** 카드뉴스 전체. */
    public List<CardNewsItem> findAll() {
        return cards.findAll();
    }
}
