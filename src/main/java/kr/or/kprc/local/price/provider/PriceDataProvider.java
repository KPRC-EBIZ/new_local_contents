package kr.or.kprc.local.price.provider;

import tools.jackson.databind.JsonNode;

public interface PriceDataProvider {
    JsonNode workbook();
}
