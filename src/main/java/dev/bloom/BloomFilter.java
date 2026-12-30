package dev.bloom;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicLongArray;

public class BloomFilter {
    private final AtomicLongArray words;
    private final long bits;
    private final int hashes;

    public BloomFilter(long capacity, double fpRate) {
        long m = (long) Math.ceil(-capacity * Math.log(fpRate) / (Math.log(2) * Math.log(2)));
        words = new AtomicLongArray(Math.toIntExact((m + 63) / 64));
        bits = words.length() * 64L;
        hashes = Math.max(1, (int) Math.round((double) bits / capacity * Math.log(2)));
    }

    public void add(String value) {
        long h1 = hash(value, 0xcbf29ce484222325L);
        long h2 = hash(value, 0x9e3779b97f4a7c15L) | 1;
        for (int i = 0; i < hashes; i++) {
            long bit = Math.floorMod(h1 + i * h2, bits);
            long mask = 1L << (bit % 64);
            words.getAndUpdate((int) (bit / 64), w -> w | mask);
        }
    }

    public boolean mightContain(String value) {
        long h1 = hash(value, 0xcbf29ce484222325L);
        long h2 = hash(value, 0x9e3779b97f4a7c15L) | 1;
        for (int i = 0; i < hashes; i++) {
            long bit = Math.floorMod(h1 + i * h2, bits);
            if ((words.get((int) (bit / 64)) & (1L << (bit % 64))) == 0) return false;
        }
        return true;
    }

    // FNV-1a followed by a MurmurHash3 finalizer to spread the bits
    private static long hash(String value, long seed) {
        long h = seed;
        for (byte b : value.getBytes(StandardCharsets.UTF_8)) {
            h = (h ^ (b & 0xff)) * 0x100000001b3L;
        }
        h = (h ^ (h >>> 33)) * 0xff51afd7ed558ccdL;
        h = (h ^ (h >>> 33)) * 0xc4ceb9fe1a85ec53L;
        return h ^ (h >>> 33);
    }
}
