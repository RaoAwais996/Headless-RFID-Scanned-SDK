package com.eralink.unionuhfreader.service;

import java.util.List;

interface KioskScanApi {
    boolean postScan(String kioskId, List<String> epcs);

    boolean postClearSession(String kioskId);
}
