package com.learneo.common.util;

import java.util.Set;
import java.util.UUID;

import com.learneo.common.exception.BadRequestException;

public final class FileUtil {

    private static final Set<String> ALLOWED_RESOURCE_EXTENSIONS = Set.of(
            "pdf", "png", "jpg", "jpeg", "webp",
            "doc", "docx", "txt", "md",
            "java", "py", "js", "html", "css", "sql", "zip"
    );

    private FileUtil() {
    }

    public static String getExtension(String filename) {
        if (ValidationUtil.isBlank(filename)) {
            return "";
        }
        int lastDot = filename.lastIndexOf('.');
        if (lastDot < 0 || lastDot == filename.length() - 1) {
            return "";
        }
        return filename.substring(lastDot + 1).toLowerCase();
    }

    public static boolean isAllowedResourceExtension(String filename) {
        String ext = getExtension(filename);
        return ALLOWED_RESOURCE_EXTENSIONS.contains(ext);
    }

    /**
     * Generates a safe unique filename while preserving an allowed extension.
     */
    public static String buildSafeStorageFilename(String originalFilename) {
        if (!isAllowedResourceExtension(originalFilename)) {
            throw new BadRequestException("Unsupported file type. Allowed types: " + ALLOWED_RESOURCE_EXTENSIONS);
        }
        String ext = getExtension(originalFilename);
        return UUID.randomUUID() + "." + ext;
    }
}
