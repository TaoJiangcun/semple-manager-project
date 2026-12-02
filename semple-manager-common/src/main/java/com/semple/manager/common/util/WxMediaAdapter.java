package com.semple.manager.common.util;

import org.json.JSONArray;
import org.json.JSONObject;
import java.net.URI;
import java.nio.charset.StandardCharsets;

/** Fila媒体接口适配，URL不再转换为服务器文件路径。 */
public final class WxMediaAdapter {
    private WxMediaAdapter() { }

    public static String fileUrl(String value) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException("图片URL不能为空");
        String url = value.trim();
        if (url.startsWith("[")) {
            JSONArray urls = new JSONArray(url);
            if (urls.length() != 1) throw new IllegalArgumentException("单次CDN上传需要一个图片URL");
            url = urls.getString(0);
        }
        url = encodeIllegalCharacters(url.trim());
        URI uri = URI.create(url);
        if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                || uri.getHost() == null || uri.getUserInfo() != null) {
            throw new IllegalArgumentException("CDN上传必须传完整HTTP/HTTPS文件URL，不能传服务器路径");
        }
        return url;
    }

    /** Preserve URL separators and existing escapes; encode raw filename characters as UTF-8. */
    private static String encodeIllegalCharacters(String url) {
        StringBuilder encoded = new StringBuilder();
        String allowed = "-._~:/?#[]@!$&'()*+,;=";
        for (int offset = 0; offset < url.length();) {
            int codePoint = url.codePointAt(offset);
            if (codePoint == '%' && offset + 2 < url.length()
                    && Character.digit(url.charAt(offset + 1), 16) >= 0
                    && Character.digit(url.charAt(offset + 2), 16) >= 0) {
                encoded.append(url, offset, offset + 3);
                offset += 3;
                continue;
            }
            if ((codePoint >= 'a' && codePoint <= 'z') || (codePoint >= 'A' && codePoint <= 'Z')
                    || (codePoint >= '0' && codePoint <= '9') || allowed.indexOf(codePoint) >= 0) {
                encoded.appendCodePoint(codePoint);
            } else {
                byte[] bytes = new String(Character.toChars(codePoint)).getBytes(StandardCharsets.UTF_8);
                for (byte value : bytes) {
                    int unsigned = value & 0xff;
                    encoded.append('%').append("0123456789ABCDEF".charAt(unsigned >>> 4))
                            .append("0123456789ABCDEF".charAt(unsigned & 15));
                }
            }
            offset += Character.charCount(codePoint);
        }
        return encoded.toString();
    }

    public static JSONObject uploadRequest(String guid, String url) {
        return new JSONObject().put("guid", guid).put("file_url", fileUrl(url))
                .put("file_type", 1).put("to_silk", true);
    }

    /** 保留新字段，同时兼容现有图片发送调用方的字段名。 */
    public static JSONObject uploadResult(JSONObject data) {
        if (data.getString("fileId").trim().isEmpty()) throw new IllegalArgumentException("CDN返回fileId为空");
        return new JSONObject(data.toString()).put("file_id", data.getString("fileId"))
                .put("aes_key", data.getString("aesKey")).put("file_size", data.getInt("fileSize"))
                .put("file_md5", data.getString("md5")).put("image_width", data.getInt("width"))
                .put("image_height", data.getInt("height"));
    }

    public static JSONObject imageRequest(String guid, String conversationId, String fileId, Integer size,
            Integer width, Integer height, String aesKey, String md5) {
        JSONObject image = new JSONObject().put("file_id", fileId).put("size", size)
                .put("width", width).put("height", height).put("aes_key", aesKey)
                .put("md5", md5).put("is_hd", true);
        return new JSONObject().put("guid", guid).put("conversation_id", conversationId).put("image", image);
    }
}
