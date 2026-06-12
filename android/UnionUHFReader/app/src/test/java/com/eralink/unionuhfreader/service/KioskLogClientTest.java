package com.eralink.unionuhfreader.service;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 25)
public class KioskLogClientTest {

    @Before
    public void setUp() {
        KioskLogClient.resetForTest();
    }

    @After
    public void tearDown() {
        KioskLogClient.resetForTest();
    }

    @Test
    public void enqueue_queueCapDropsOldest() {
        for (int i = 0; i < KioskLogClient.QUEUE_CAP + 1; i++) {
            KioskLogClient.enqueue(i, "I", "line-" + i);
        }
        assertEquals(KioskLogClient.QUEUE_CAP, KioskLogClient.queueSize());
        List<KioskLogClient.LogLine> drained = new ArrayList<>();
        KioskLogClient.drainBatch(drained, 1);
        assertEquals(1L, drained.get(0).ts);
    }

    @Test
    public void drainBatch_drainsAtMost100_remainingStaysQueued() {
        for (int i = 0; i < 150; i++) {
            KioskLogClient.enqueue(i, "I", "line-" + i);
        }
        List<KioskLogClient.LogLine> batch = new ArrayList<>();
        int drained = KioskLogClient.drainBatch(batch, KioskLogClient.FLUSH_MAX_LINES);
        assertEquals(100, drained);
        assertEquals(100, batch.size());
        assertEquals(50, KioskLogClient.queueSize());
    }

    @Test
    public void truncateMsg_capsAt500Chars() {
        StringBuilder longMsg = new StringBuilder();
        for (int i = 0; i < 600; i++) {
            longMsg.append('x');
        }
        String truncated = KioskLogClient.truncateMsg(longMsg.toString());
        assertEquals(500, truncated.length());
    }

    @Test
    public void enqueue_neverThrowsOnNullOrGarbage() {
        KioskLogClient.enqueue(0, null, null);
        KioskLogClient.enqueue(1, "BAD", null);
        KioskLogClient.enqueue(2, "E", "ok");
        assertEquals(3, KioskLogClient.queueSize());
        List<KioskLogClient.LogLine> batch = new ArrayList<>();
        KioskLogClient.drainBatch(batch, 3);
        assertEquals("I", batch.get(0).level);
        assertEquals("I", batch.get(1).level);
        assertEquals("", batch.get(0).msg);
    }

    @Test
    public void flushOnce_dropsBatchAfterDoublePostFailure() {
        AtomicInteger attempts = new AtomicInteger();
        KioskLogClient.setPosterForTest(json -> {
            attempts.incrementAndGet();
            return false;
        });
        KioskLogClient.enqueue(1, "I", "test");
        KioskLogClient.flushOnceForTest();
        assertEquals(2, attempts.get());
        assertEquals(0, KioskLogClient.queueSize());
    }
}
