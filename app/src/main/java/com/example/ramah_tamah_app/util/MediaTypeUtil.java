package com.example.ramah_tamah_app.util;

import okhttp3.MediaType;

public class MediaTypeUtil {
    public static MediaType getCsvMediaType() {
        return MediaType.parse("text/csv");
    }
}