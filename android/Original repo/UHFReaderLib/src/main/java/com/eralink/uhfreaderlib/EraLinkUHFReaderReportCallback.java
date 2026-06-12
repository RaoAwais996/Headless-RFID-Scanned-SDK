package com.eralink.uhfreaderlib;

public interface EraLinkUHFReaderReportCallback {
    void report(byte reader_id, int report_cmd_code, final byte[] report_data, int report_data_len);
}
