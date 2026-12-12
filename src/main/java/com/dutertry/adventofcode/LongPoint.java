package com.dutertry.adventofcode;

public record LongPoint(long x, long y) {
    public LongPoint add(LongPoint other) {
        return new LongPoint(x + other.x, y + other.y);
    }

    public LongPoint subtract(LongPoint other) {
        return new LongPoint(x - other.x, y - other.y);
    }

    public LongPoint opposite() {
        return new LongPoint(-x, -y);
    }

    public long distance(LongPoint other) {
        return Math.abs(x - other.x) + Math.abs(y - other.y);
    }
}
