package com.eralink.unionuhfreader.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.List;

/** Builds JSON request bodies for kiosk log shipping API. */
final class KioskLogPayload {

    private static final Gson GSON = new Gson();

    private KioskLogPayload() {
    }

    static String logJson(String kioskId, List<KioskLogClient.LogLine> lines) {
        try {
            JsonObject body = new JsonObject();
            body.addProperty("kiosk_id", kioskId != null ? kioskId : "");
            JsonArray arr = new JsonArray();
            if (lines != null) {
                for (KioskLogClient.LogLine line : lines) {
                    if (line == null) {
                        continue;
                    }
                    JsonObject entry = new JsonObject();
                    entry.addProperty("ts", line.ts);
                    entry.addProperty("level", line.level != null ? line.level : "I");
                    entry.addProperty("msg", line.msg != null ? line.msg : "");
                    arr.add(entry);
                }
            }
            body.add("lines", arr);
            return GSON.toJson(body);
        } catch (Throwable t) {
            return "{\"kiosk_id\":\"" + safe(kioskId) + "\",\"lines\":[]}";
        }
    }

    private static String safe(String s) {
        return s != null ? s.replace("\"", "") : "";
    }
}
