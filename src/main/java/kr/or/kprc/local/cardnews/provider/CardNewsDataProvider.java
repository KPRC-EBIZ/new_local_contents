package kr.or.kprc.local.cardnews.provider;

import java.util.List;
import kr.or.kprc.local.cardnews.dto.CardNewsItem;

public interface CardNewsDataProvider {
    List<CardNewsItem> findAll();
}
