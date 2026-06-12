package com.eralink.uhfreaderlib;

import java.util.concurrent.ConcurrentLinkedQueue;

class CachePool {
    private final ConcurrentLinkedQueue<CacheNode> poolFor64Bytes = new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<CacheNode> poolFor128Bytes = new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<CacheNode> poolFor256Bytes = new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<CacheNode> poolFor512Bytes = new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<CacheNode> poolFor1024Bytes = new ConcurrentLinkedQueue<>();

    private CachePool() {
        for (int i = 0; i < 500; ++i) {
            poolFor64Bytes.add(new CacheNode(new byte[64]));
        }
    }

    private static class SingletonClassInstance {
        private static final CachePool instance = new CachePool();
    }

    public static CachePool getInstance() {
        return SingletonClassInstance.instance;
    }

    public CacheNode obtain(int size) {
        if (0 > size || 1024 < size) {
            return null;
        }

        if (0 == size) {
            return new CacheNode(new byte[0]);
        }

        CacheNode node;
        int bufferCapacity = 64;
        if (size <= 64) {
            node = poolFor64Bytes.poll();
        } else if (size <= 128) {
            bufferCapacity = 128;
            node = poolFor128Bytes.poll();
        } else if (size <= 256) {
            bufferCapacity = 256;
            node = poolFor256Bytes.poll();
        } else /* if (size <= 1024) */ {
            bufferCapacity = 1024;
            node = poolFor1024Bytes.poll();
        }

        if (node == null) {
            node = new CacheNode(new byte[bufferCapacity]);
        }

        return node;
    }

    public boolean release(CacheNode node) {
        if (null == node || null == node.getBuffer() || 0 == node.getBuffer().length) {
            return true;
        }

        if (64 == node.getBuffer().length) {
            return poolFor64Bytes.add(node);
        } else if (128 == node.getBuffer().length) {
            return poolFor128Bytes.add(node);
        } else if (256 == node.getBuffer().length) {
            return poolFor256Bytes.add(node);
        } else if (512 == node.getBuffer().length) {
            return poolFor512Bytes.add(node);
        } else if (1024 == node.getBuffer().length) {
            return poolFor1024Bytes.add(node);
        }

        return true;
    }
}
