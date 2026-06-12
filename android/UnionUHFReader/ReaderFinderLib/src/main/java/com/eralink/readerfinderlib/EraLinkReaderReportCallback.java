package com.eralink.readerfinderlib;

public interface EraLinkReaderReportCallback {
    void report(final byte[] report_data, int report_data_len);
}
