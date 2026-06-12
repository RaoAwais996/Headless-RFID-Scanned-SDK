package com.eralink.unionuhfreader.service;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BinPresenceTrackerTest {

    private static final long TIMEOUT = 1500;
    private static final long DEBOUNCE = 600;
    private static final long MAX_WAIT = 3000;
    private static final long EMPTY_CLEAR = 5000;

    private static final String EPC_A = "3000CD265BB81259E9000001";
    private static final String EPC_B = "3000CD265BB81259E9000002";

    private BinPresenceTracker newTracker() {
        return new BinPresenceTracker(TIMEOUT, DEBOUNCE, MAX_WAIT, EMPTY_CLEAR);
    }

    @Test
    public void onEpcSeen_addsToSnapshot() {
        BinPresenceTracker tracker = newTracker();
        tracker.onEpcSeen(EPC_A, 1000);
        assertEquals(Collections.singletonList(EPC_A), tracker.currentSnapshot());
    }

    @Test
    public void onEpcSeen_emptyEpcIgnored() {
        BinPresenceTracker tracker = newTracker();
        tracker.onEpcSeen("", 1000);
        tracker.onEpcSeen(null, 1000);
        assertTrue(tracker.currentSnapshot().isEmpty());
    }

    @Test
    public void onEpcSeen_resSeenDoesNotResetDebounceClock() {
        BinPresenceTracker tracker = newTracker();
        tracker.onEpcSeen(EPC_A, 0);
        tracker.onScanPostSucceeded(Collections.singletonList(EPC_A));

        tracker.onEpcSeen(EPC_A, 100);
        BinPresenceTracker.Action action = tracker.sweep(700);
        assertEquals(BinPresenceTracker.ActionType.NONE, action.type);
    }

    @Test
    public void sweep_maxWaitForcesPostDespiteContinuousChurn() {
        BinPresenceTracker tracker = newTracker();
        tracker.onEpcSeen(EPC_A, 0);
        tracker.sweep(50);
        for (int i = 1; i <= 5; i++) {
            long t = i * 400L;
            tracker.onEpcSeen("3000CD265BB81259E900000" + (i + 2), t);
            tracker.onEpcSeen(EPC_A, t);
            tracker.sweep(t);
        }
        BinPresenceTracker.Action action = tracker.sweep(3050);
        assertEquals(BinPresenceTracker.ActionType.POST_SCAN, action.type);
        assertTrue(action.epcs.size() >= 2);
    }

    @Test
    public void sweep_debounceBlocksPostUntilQuietPeriod() {
        BinPresenceTracker tracker = newTracker();
        tracker.onEpcSeen(EPC_A, 0);

        assertEquals(BinPresenceTracker.ActionType.NONE, tracker.sweep(200).type);
        assertEquals(BinPresenceTracker.ActionType.NONE, tracker.sweep(500).type);

        BinPresenceTracker.Action action = tracker.sweep(600);
        assertEquals(BinPresenceTracker.ActionType.POST_SCAN, action.type);
        assertEquals(Collections.singletonList(EPC_A), action.epcs);
    }

    @Test
    public void sweep_prunesStaleEpcAfterTimeout() {
        BinPresenceTracker tracker = newTracker();
        tracker.onEpcSeen(EPC_A, 0);

        tracker.sweep(1600);
        assertTrue(tracker.currentSnapshot().isEmpty());
    }

    @Test
    public void sweep_postsReducedSnapshotWhenTagRemoved() {
        BinPresenceTracker tracker = newTracker();
        tracker.onEpcSeen(EPC_A, 0);
        tracker.onEpcSeen(EPC_B, 0);
        tracker.sweep(600);
        tracker.onScanPostSucceeded(Arrays.asList(EPC_A, EPC_B));

        tracker.onEpcSeen(EPC_A, 3000);
        tracker.sweep(3200);

        BinPresenceTracker.Action action = tracker.sweep(3900);
        assertEquals(BinPresenceTracker.ActionType.POST_SCAN, action.type);
        assertEquals(Collections.singletonList(EPC_A), action.epcs);
    }

    @Test
    public void sweep_noDuplicatePostWhenSnapshotUnchanged() {
        BinPresenceTracker tracker = newTracker();
        tracker.onEpcSeen(EPC_A, 0);
        tracker.sweep(600);
        tracker.onScanPostSucceeded(Collections.singletonList(EPC_A));

        tracker.onEpcSeen(EPC_A, 700);
        assertEquals(BinPresenceTracker.ActionType.NONE, tracker.sweep(1300).type);
    }

    @Test
    public void sweep_snapshotIsSorted() {
        BinPresenceTracker tracker = newTracker();
        tracker.onEpcSeen(EPC_B, 0);
        tracker.onEpcSeen(EPC_A, 0);

        BinPresenceTracker.Action action = tracker.sweep(600);
        assertEquals(Arrays.asList(EPC_A, EPC_B), action.epcs);
    }

    @Test
    public void sweep_noClearOnBootWhenNeverScanned() {
        BinPresenceTracker tracker = newTracker();
        assertTrue(tracker.isClearedAfterEmpty());

        tracker.sweep(6000);
        assertEquals(BinPresenceTracker.ActionType.NONE, tracker.sweep(6000).type);
    }

    @Test
    public void sweep_clearSessionAfterEmptyPeriod() {
        BinPresenceTracker tracker = newTracker();
        tracker.onEpcSeen(EPC_A, 0);
        tracker.sweep(600);
        tracker.onScanPostSucceeded(Collections.singletonList(EPC_A));
        assertFalse(tracker.isClearedAfterEmpty());

        tracker.sweep(2000);
        assertEquals(BinPresenceTracker.ActionType.NONE, tracker.sweep(3000).type);

        BinPresenceTracker.Action action = tracker.sweep(8000);
        assertEquals(BinPresenceTracker.ActionType.POST_CLEAR, action.type);
    }

    @Test
    public void sweep_clearNotRepeatedWhileInFlight() {
        BinPresenceTracker tracker = newTracker();
        tracker.onEpcSeen(EPC_A, 0);
        tracker.sweep(600);
        tracker.onScanPostSucceeded(Collections.singletonList(EPC_A));

        tracker.sweep(2000);
        assertEquals(BinPresenceTracker.ActionType.POST_CLEAR, tracker.sweep(8000).type);
        assertEquals(BinPresenceTracker.ActionType.NONE, tracker.sweep(8500).type);
    }

    @Test
    public void onClearPostFailed_allowsRetry() {
        BinPresenceTracker tracker = newTracker();
        tracker.onEpcSeen(EPC_A, 0);
        tracker.sweep(600);
        tracker.onScanPostSucceeded(Collections.singletonList(EPC_A));
        tracker.sweep(2000);

        tracker.sweep(8000);
        tracker.onClearPostFailed();

        assertEquals(BinPresenceTracker.ActionType.POST_CLEAR, tracker.sweep(9000).type);
    }

    @Test
    public void snapshotsEqual_comparesSortedLists() {
        assertTrue(BinPresenceTracker.snapshotsEqual(
                Arrays.asList(EPC_A, EPC_B),
                Arrays.asList(EPC_A, EPC_B)));
        assertFalse(BinPresenceTracker.snapshotsEqual(
                Collections.singletonList(EPC_A),
                Arrays.asList(EPC_A, EPC_B)));
    }
}
