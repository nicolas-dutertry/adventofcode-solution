package com.dutertry.adventofcode;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

public class AdventObjectMap<T> {
    private final List<List<T>> lines;
    private final int xSize;
    private final int ySize;

    public AdventObjectMap(List<List<T>> lines) {
        this.lines = lines;
        this.xSize = lines.get(0).size();
        this.ySize = lines.size();
    }

    public AdventObjectMap(int xSize, int ySize, T fill) {
        Validate.notNull(fill, "Parameter fill must not be null");
        this.xSize = xSize;
        this.ySize = ySize;
        this.lines = new ArrayList<>(ySize);
        for(int y = 0; y < ySize; y++) {
            List<T> line = new ArrayList<>(xSize);
            lines.add(line);
            for(int x = 0; x < xSize; x++) {
                line.add(fill);
            }
        }
    }

    public int getXSize() {
        return xSize;
    }

    public int getYSize() {
        return ySize;
    }

    public boolean isPointInMap(Point point) {
        return point.x() >= 0 && point.x() < xSize && point.y() >= 0 && point.y() < ySize;
    }

    public T getObject(int x, int y) {
        if(x < 0 || x >= xSize || y < 0 || y >= ySize) {
            return null;
        }
        return lines.get(y).get(x);
    }

    public T getObject(Point point) {
        return getObject(point.x(), point.y());
    }

    public void setObject(Point point, T object) {
        setObject(point.x(), point.y(), object);
    }

    public void setObject(int x, int y, T object) {
        Validate.notNull(object, "Parameter object must not be null");
        T current = getObject(x, y);
        if(current == null || current.equals(object)) {
            return;
        }
        List<T> line = lines.get(y);
        line.set(x, object);
    }

    public Point find(T object) {
        for(int x = 0; x < xSize; x++) {
            for(int y = 0; y < ySize; y++) {
                if(object.equals(getObject(x, y))) {
                    return new Point(x, y);
                }
            }
        }
        return null;
    }

    public AdventObjectMap<T> rotateRight() {
        List<List<T>> lines = new ArrayList<>(xSize);
        for(int x = 0; x < xSize; x++) {
            List<T> line = new ArrayList<>(ySize);
            for(int y = ySize - 1; y >= 0; y--) {
                line.add(getObject(x, y));
            }
            lines.add(line);
        }
        return new AdventObjectMap<>(lines);
    }

    public AdventObjectMap<T> rotateLeft() {
        List<List<T>> lines = new ArrayList<>(xSize);
        for(int x = xSize - 1; x >= 0; x--) {
            List<T> line = new ArrayList<>(ySize);
            for(int y = 0; y < ySize; y++) {
                line.add(getObject(x, y));
            }
            lines.add(line);
        }
        return new AdventObjectMap<>(lines);
    }

    public AdventObjectMap<T> flip() {
        List<List<T>> lines = new ArrayList<>(ySize);
        for(int y = 0; y < ySize; y++) {
            List<T> line = new ArrayList<>(xSize);
            for(int x = xSize - 1; x >= 0; x--) {
                line.add(getObject(x, y));
            }
            lines.add(line);
        }
        return new AdventObjectMap<>(lines);
    }

    public void print(PrintStream out) {
        int maxLength = 0;
        for(List<T> line : lines) {
            for(T object : line) {
                maxLength = Math.max(maxLength, object.toString().length());
            }
        }

        for(List<T> line : lines) {
            for (T object : line) {
                String s = StringUtils.leftPad(object.toString(), maxLength);
                out.print("[");
                out.print(s);
                out.print("] ");
            }
            out.println();
        }
    }

}
