package kr.or.kprc.local.cardnews.provider;

import java.util.List;
import kr.or.kprc.local.cardnews.dto.CardNewsItem;

/** 카드뉴스 목록을 제공하는 계약. */
public interface CardNewsDataProvider {
    /** 카드뉴스 전체. */
    List<CardNewsItem> findAll();
}
