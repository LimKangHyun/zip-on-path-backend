package egovframework.global.crawling.util;

import java.util.LinkedHashMap;
import java.util.Map;

public class FileNameTranslator {

    private static final Map<String, String> DICTIONARY = new LinkedHashMap<>();

    static {
        DICTIONARY.put("매입임대주택", "Purchase_Rental_Housing");
        DICTIONARY.put("예비입주자", "Reserve_Tenants");
        DICTIONARY.put("입주자모집공고", "Recruitment_Notice");
        DICTIONARY.put("모집공고", "Recruitment_Notice");
        DICTIONARY.put("청년", "Youth");
        DICTIONARY.put("년", "Y");
        DICTIONARY.put("차", "th");
    }

    public static String createLHFileNameKo(String rawName) {
        if (rawName.toLowerCase().endsWith(".xlsx")) {
            rawName = rawName.substring(0, rawName.length() - 5);
        }

        int start = rawName.indexOf("]") + 1;
        int end = rawName.indexOf("모집공고") + 4;

        if (end == 3) end = rawName.length();

        String resultName = rawName.substring(start, end).trim().replace(" ", "_");
        return formatingFileNameEn("LH", resultName);
    }

    public static String createSHFileNameKo(String rawName) {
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
