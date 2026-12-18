package kr.or.kprc.local.price.provider;

import tools.jackson.databind.JsonNode;

/** 가격 워크북(품목 JSON 배열) 공급자. */
public interface PriceDataProvider {

    /** 품목 배열. 각 원소는 id를 가진다. */
    JsonNode workbook();
}
