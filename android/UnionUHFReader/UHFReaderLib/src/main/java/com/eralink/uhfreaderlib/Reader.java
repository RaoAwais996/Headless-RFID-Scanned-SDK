package com.eralink.uhfreaderlib;

interface Reader {
    int open();
    int close();
    int read(byte[] buffer, final int[] offset, int size);
    int write(final byte[] buffer, final int offset, final int len);
}
