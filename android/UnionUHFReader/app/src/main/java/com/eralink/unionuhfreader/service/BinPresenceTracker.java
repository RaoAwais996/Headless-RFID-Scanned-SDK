package com.eralink.unionuhfreader.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks which EPCs are currently in the bin and decides when to POST scan/clear.
 * Pure Java — no Android or HTTP dependencies (unit-testable).
 */
public final class BinPresenceTracker {

    public enum ActionType {
        NONE,
        POST_SCAN,
        POST_CLEAR
    }

    public static final class Action {
        public final ActionType type;
        public final List<String> epcs;

        private Action(ActionType type, List<String> epcs) {
            this.type = type;
            this.epcs = epcs;
        }

        public static Action none() {
            return new Action(ActionType.NONE, Collections.emptyList());
        }

        public static Action postScan(List<String> epcs) {
            return new Action(ActionType.POST_SCAN, Collections.unmodifiableList(new ArrayList<>(epcs)));
        }

        public static Action postClear() {
            return new Action(ActionType.POST_CLEAR, Collections.emptyList());
        }
    }

    private final long presenceTimeoutMs;
    private final long postDebounceMs;
    private final long postMaxWaitMs;
    private final long emptyClearMs;

    private final ConcurrentHashMap<String, Long> present = new ConcurrentHashMap<>();
    private long lastChangeAt;
    private long pendingPostSinceMs;
    private List<String> lastPostedSnapshot = Collections.emptyList();
    private boolean clearedAfterEmpty = true;
    private long emptySinceMs;
    private boolean clearInFlight;

    public BinPresenceTracker(long presenceTimeoutMs, long postDebounceMs,
                              long postMaxWaitMs, long emptyClearMs) {
        this.presenceTimeoutMs = presenceTimeoutMs;
        this.postDebounceMs = postDebounceMs;
        this.postMaxWaitMs = postMaxWaitMs;
        this.emptyClearMs = emptyClearMs;
    }

    public static BinPresenceTracker fromScannerConfig() {
        return new BinPresenceTracker(
                ScannerConfig.PRESENCE_TIMEOUT_MS,
                ScannerConfig.POST_DEBOUNCE_MS,
                ScannerConfig.POST_MAX_WAIT_MS,
                ScannerConfig.EMPTY_CLEAR_MS);
    }

    public void onEpcSeen(String epc, long nowMs) {
        try {
            if (epc == null || epc.isEmpty()) {
                return;
            }
            Long previous = present.put(epc, nowMs);
            if (previous == null) {
                lastChangeAt = nowMs;
            }
        } catch (Throwable ignored) {
            // Never crash the SDK callback path
        }
    }

    public Action sweep(long nowMs) {
        try {
            return sweepInternal(nowMs);
        } catch (Throwable ignored) {
            return Action.none();
        }
    }

    private Action sweepInternal(long nowMs) {
        boolean removed = pruneStale(nowMs);
        if (removed) {
            lastChangeAt = nowMs;
        }

        List<String> snapshot = buildSnapshot();

        if (snapshot.isEmpty()) {
            if (emptySinceMs == 0) {
                emptySinceMs = nowMs;
            } else if (!clearedAfterEmpty && !clearInFlight
                    && (nowMs - emptySinceMs) >= emptyClearMs) {
                clearInFlight = true;
                return Action.postClear();
            }
            return Action.none();
        }

        emptySinceMs = 0;

        if (snapshotsEqual(snapshot, lastPostedSnapshot)) {
            pendingPostSinceMs = 0;
            return Action.none();
        }
        if (pendingPostSinceMs == 0) {
            pendingPostSinceMs = nowMs;
        }
        boolean quietPeriodElapsed = (nowMs - lastChangeAt) >= postDebounceMs;
        boolean maxWaitElapsed = (nowMs - pendingPostSinceMs) >= postMaxWaitMs;
        if (!quietPeriodElapsed && !maxWaitElapsed) {
            return Action.none();
        }

        return Action.postScan(snapshot);
    }

    public void onScanPostSucceeded(List<String> snapshot) {
        try {
            lastPostedSnapshot = snapshot != null
                    ? new ArrayList<>(snapshot) : Collections.emptyList();
            clearedAfterEmpty = false;
            pendingPostSinceMs = 0;
        } catch (Throwable ignored) {
        }
    }

    public void onClearPostSucceeded() {
        try {
            lastPostedSnapshot = Collections.emptyList();
            clearedAfterEmpty = true;
            emptySinceMs = 0;
            clearInFlight = false;
        } catch (Throwable ignored) {
        }
    }

    public void onClearPostFailed() {
        try {
            clearInFlight = false;
        } catch (Throwable ignored) {
        }
    }

    public List<String> currentSnapshot() {
        return buildSnapshot();
    }

    public boolean isClearedAfterEmpty() {
        return clearedAfterEmpty;
    }

    private boolean pruneStale(long nowMs) {
        boolean removed = false;
        Iterator<Map.Entry<String, Long>> it = present.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Long> entry = it.next();
            if (nowMs - entry.getValue() > presenceTimeoutMs) {
                it.remove();
                removed = true;
            }
        }
        return removed;
    }

    private List<String> buildSnapshot() {
        List<String> snapshot = new ArrayList<>(present.keySet());
        Collections.sort(snapshot);
        return snapshot;
    }

    static boolean snapshotsEqual(List<String> a, List<String> b) {
        if (a.size() != b.size()) {
            return false;
        }
        for (int i = 0; i < a.size(); i++) {
            if (!a.get(i).equals(b.get(i))) {
                return false;
            }
        }
        return true;
    }
}
