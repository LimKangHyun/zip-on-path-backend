package egovframework.domain.announce.crawling.util;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class FileNameTransLator {

    private static final Map<String, String> DICTIONARY = new LinkedHashMap<>();

    static {
        // 주 키워드
        DICTIONARY.put("매입임대주택", "Purchase_Rental_Housing");
        DICTIONARY.put("예비입주자", "Reserve_Tenants");
        DICTIONARY.put("입주자모집공고", "Recruitment_Notice");
        DICTIONARY.put("모집공고", "Recruitment_Notice");
        DICTIONARY.put("청년", "Youth");

        // 날짜 및 기타
        DICTIONARY.put("년", "Y");
        DICTIONARY.put("차", "th");
    }

    public static String createLhFileNameKo(String rawName) {
        int start = rawName.indexOf("]") + 1;
        int end = rawName.indexOf("모집공고") + 4;

        if (end == 3) end = rawName.length();

        String resultName = rawName.substring(start, end).trim().replace(" ", "_");
        return formatingFileNameEn("LH", resultName);
    }

    public static String createShFileNameKo(String rawName) {
        int start = rawName.indexOf(" ") + 1;
        int end = rawName.indexOf("모집공고") + 4;

        if (end == 3) end = rawName.length();

        String resultName = rawName.substring(start, end).trim().replace(" ", "_");

        return formatingFileNameEn("SH", resultName);
    }

    public static String formatingFileNameEn(String prefix, String fileNameKo) {

        for (Map.Entry<String, String> entry : DICTIONARY.entrySet()) {
            fileNameKo = fileNameKo.replace(entry.getKey(), entry.getValue());
        }
        return prefix + "_" + fileNameKo + ".xlsx";
    }

}
