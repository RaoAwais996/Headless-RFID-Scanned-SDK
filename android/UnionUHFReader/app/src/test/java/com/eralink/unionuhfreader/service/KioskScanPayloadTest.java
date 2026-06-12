package com.eralink.unionuhfreader.service;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;

public class KioskScanPayloadTest {

    private static final String KIOSK_ID = "GT3SYDM2EH";
    private static final String EPC_A = "3000CD265BB81259E9000001";
    private static final String EPC_B = "3000CD265BB81259E9000002";

    @Test
    public void scanJson_includesKioskIdAndEpcsArray() {
        String json = KioskScanPayload.scanJson(KIOSK_ID, Arrays.asList(EPC_B, EPC_A));
        JsonObject body = new JsonParser().parse(json).getAsJsonObject();

        assertEquals(KIOSK_ID, body.get("kiosk_id").getAsString());
        assertEquals(2, body.getAsJsonArray("epcs").size());
        assertEquals(EPC_B, body.getAsJsonArray("epcs").get(0).getAsString());
        assertEquals(EPC_A, body.getAsJsonArray("epcs").get(1).getAsString());
    }

    @Test
    public void scanJson_emptyEpcsArray() {
        String json = KioskScanPayload.scanJson(KIOSK_ID, Collections.emptyList());
        JsonObject body = new JsonParser().parse(json).getAsJsonObject();

        assertEquals(KIOSK_ID, body.get("kiosk_id").getAsString());
        assertEquals(0, body.getAsJsonArray("epcs").size());
    }

    @Test
    public void clearSessionJson_includesKioskIdOnly() {
        String json = KioskScanPayload.clearSessionJson(KIOSK_ID);
        JsonObject body = new JsonParser().parse(json).getAsJsonObject();

        assertEquals(KIOSK_ID, body.get("kiosk_id").getAsString());
        assertEquals(1, body.size());
    }
}
