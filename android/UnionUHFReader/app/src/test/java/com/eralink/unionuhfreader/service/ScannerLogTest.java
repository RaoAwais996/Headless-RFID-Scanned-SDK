package com.eralink.unionuhfreader.service;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 25)
public class ScannerLogTest {

    @Before
    public void clearLog() {
        KioskLogClient.resetForTest();
        ScannerLog.resetForTest();
    }

    @Test
    public void snapshot_keepsLast500Lines() {
        for (int i = 0; i < 550; i++) {
            ScannerLog.i("line-" + i);
        }
        assertEquals(500, ScannerLog.snapshot().size());
        assertTrue(ScannerLog.snapshot().get(0).contains("line-50"));
        assertTrue(ScannerLog.snapshot().get(499).contains("line-549"));
    }

    @Test
    public void setOkStatus_clearsErrorState() {
        ScannerLog.e("something broke");
        assertTrue(ScannerLog.isErrorState());

        ScannerLog.setOkStatus("all good");
        assertFalse(ScannerLog.isErrorState());
        assertEquals("RFID Scanner", ScannerLog.getStatusTitle());
        assertEquals("all good", ScannerLog.getStatusText());
    }
}
