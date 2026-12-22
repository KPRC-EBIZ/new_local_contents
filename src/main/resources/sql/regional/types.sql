-- 지역별 가격표: 대분류와 품종 목록
-- 구·신규 가격 중 조회 기간 안에 표시 대상 지역 가격이 있는 품목이
-- 하나라도 있는 품종만 남긴다. 마지막 월 가격이 비어 있어도 이전 월에 가격이 있으면 포함한다.
-- ?1/?2 = 신규 조회 구간 YYYYMM, ?3/?4 = 구 조회 구간 YYYYMM

WITH published AS (
    SELECT P.MAIN_ID, P.TYPE_ID, P.TYPE_NAME, P.REGION_NAME, P.PRICE,
           ROW_NUMBER() OVER (
               PARTITION BY P.SNAPSHOT_YEAR, P.SNAPSHOT_MONTH, P.PROD_ID, P.SALE_COND_ID
               ORDER BY P.VERSION DESC
           ) AS RN
    FROM CLOSING_PRICE_PRESENTATION P
    WHERE P.SNAPSHOT_YEAR * 100 + P.SNAPSHOT_MONTH BETWEEN ? AND ?
      AND P.SNAPSHOT_YEAR * 100 + P.SNAPSHOT_MONTH >= 202611
      AND TRIM(P.REGION_NAME) IN ('부산', '대전', '대구', '광주', '춘천', '강릉', '청주', '천안', '전주', '울산', '창원', '제주')
),
legacy_source AS (
    SELECT P.ITEMSTKOR_DS, P.AREACLAS_DS, P.RESCHPRICE,
           NVL(K.MAIN_ID, NVL(KM.MAIN_ID, 'L' || P.LCLA_CD)) AS MAIN_ID,
           NVL(K.TYPE_ID, 'L' || P.LCLA_CD || '-' || P.ITEMST_CD) AS TYPE_ID
    FROM KPAT_PRNSUMITEM P
    LEFT JOIN LEGACY_CATEGORY_MAP K
      ON K.LEGACY_ITEMST_CD = P.ITEMST_CD
     AND K.MAP_LEVEL_CD = 'TYPE'
     AND K.MAP_STATUS_CD = 'A'
     AND K.TYPE_ID IS NOT NULL
    LEFT JOIN LEGACY_CATEGORY_MAP KM
      ON KM.LEGACY_LCLA_CD = P.LCLA_CD
     AND KM.MAP_LEVEL_CD = 'MAIN'
     AND KM.MAP_STATUS_CD = 'A'
    WHERE P.PRN_YM BETWEEN ? AND ?
      AND P.PRN_YM <= '202610'
      AND P.RESCHPRICE IS NOT NULL
      AND TRIM(P.AREACLAS_DS) IN ('부산', '대전', '대구', '광주', '춘천', '강릉', '청주', '천안', '전주', '울산', '창원', '제주')
),
combined AS (
    SELECT P.MAIN_ID, P.TYPE_ID, P.TYPE_NAME,
           TRIM(P.REGION_NAME) AS REGION_NAME,
           P.PRICE
    FROM published P
    WHERE P.RN = 1

    UNION ALL

    SELECT P.MAIN_ID, P.TYPE_ID,
           NVL(CT.TYPE_NAME, P.ITEMSTKOR_DS) AS TYPE_NAME,
           TRIM(P.AREACLAS_DS) AS REGION_NAME,
           P.RESCHPRICE AS PRICE
    FROM legacy_source P
    LEFT JOIN CATEGORY_TYPE CT ON CT.TYPE_ID = P.TYPE_ID
),
shown AS (
    SELECT DISTINCT MAIN_ID, TYPE_ID, TYPE_NAME
    FROM combined
    WHERE PRICE IS NOT NULL
      AND REGION_NAME IN ('부산', '대전', '대구', '광주', '춘천', '강릉', '청주', '천안', '전주', '울산', '창원', '제주')
)
SELECT S.MAIN_ID,
       NVL(CM.MAIN_NAME, (SELECT MAX(L.LCLAKOR_DS) FROM KPAT_LCLA L WHERE 'L' || L.LCLA_CD = S.MAIN_ID)) AS MAIN_NAME,
       S.TYPE_ID,
       MAX(S.TYPE_NAME) AS TYPE_NAME
FROM shown S
LEFT JOIN CATEGORY_MAIN CM ON CM.MAIN_ID = S.MAIN_ID
GROUP BY S.MAIN_ID, CM.MAIN_NAME, S.TYPE_ID
ORDER BY S.MAIN_ID, S.TYPE_ID
