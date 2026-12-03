package kr.or.kprc.local.cardnews.service;

import java.util.List;
import kr.or.kprc.local.cardnews.dto.CardNewsItem;
import kr.or.kprc.local.cardnews.provider.CardNewsDataProvider;
import org.springframework.stereotype.Service;

@Service
public class CardNewsService {

    private final CardNewsDataProvider cards;

    public CardNewsService(CardNewsDataProvider cards) {
        this.cards = cards;
    }

    public List<CardNewsItem> findAll() {
        return cards.findAll();
    }
}
