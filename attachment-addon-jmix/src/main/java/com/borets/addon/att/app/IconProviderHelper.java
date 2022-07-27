package com.borets.addon.att.app;

import io.jmix.ui.icon.JmixIcon;

import java.util.HashMap;

public class IconProviderHelper {
    private static final HashMap<String, JmixIcon> iconMap = new HashMap<>();
    static {
        iconMap.put("xls", JmixIcon.FILE_EXCEL_O);
        iconMap.put("xlsx", JmixIcon.FILE_EXCEL_O);
        iconMap.put("pdf", JmixIcon.FILE_PDF_O);
        iconMap.put("doc", JmixIcon.FILE_WORD_O);
        iconMap.put("docx", JmixIcon.FILE_WORD_O);
        iconMap.put("jpg", JmixIcon.FILE_PICTURE_O);
        iconMap.put("jpeg", JmixIcon.FILE_PICTURE_O);
        iconMap.put("txt", JmixIcon.FILE_TEXT_O);
        iconMap.put("zip", JmixIcon.FILE_ARCHIVE_O);
        iconMap.put("rar", JmixIcon.FILE_ARCHIVE_O);
        iconMap.put("7z", JmixIcon.FILE_ARCHIVE_O);
        iconMap.put("ppt", JmixIcon.FILE_POWERPOINT_O);
        iconMap.put("pptx", JmixIcon.FILE_POWERPOINT_O);
        iconMap.put("msg", JmixIcon.SEND_O);
    }

    public static JmixIcon getIcon(String extension){
        return iconMap.getOrDefault(extension.toLowerCase(), JmixIcon.FILE_O);
    }
}
