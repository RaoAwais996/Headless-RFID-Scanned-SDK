package com.eralink.unionuhfreader.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.List;

/** Builds JSON request bodies for kiosk scan API (unit-testable). */
final class KioskScanPayload {

    private static final Gson GSON = new Gson();

    private KioskScanPayload() {
    }

    static String scanJson(String kioskId, List<String> epcs) {
        try {
            JsonObject body = new JsonObject();
            body.addProperty("kiosk_id", kioskId != null ? kioskId : "");
            JsonArray arr = new JsonArray();
            if (epcs != null) {
                for (String epc : epcs) {
                    if (epc != null && !epc.isEmpty()) {
                        arr.add(epc);
                    }
                }
            }
            body.add("epcs", arr);
            return GSON.toJson(body);
        } catch (Throwable t) {
            return "{\"kiosk_id\":\"" + safe(kioskId) + "\",\"epcs\":[]}";
        }
    }

    static String clearSessionJson(String kioskId) {
        try {
            JsonObject body = new JsonObject();
            body.addProperty("kiosk_id", kioskId != null ? kioskId : "");
            return GSON.toJson(body);
        } catch (Throwable t) {
            return "{\"kiosk_id\":\"" + safe(kioskId) + "\"}";
        }
    }

    private static String safe(String s) {
        return s != null ? s.replace("\"", "") : "";
    }
}
