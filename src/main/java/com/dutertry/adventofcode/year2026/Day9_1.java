package com.dutertry.adventofcode.year2026;

import com.dutertry.adventofcode.AdventMap;
import com.dutertry.adventofcode.Point;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Day9_1 {
    public static void main(String[] args) {

        try {
            List<String> lines = AdventUtils.getLines(9);
            AdventMap map = new AdventMap(lines);

            while(true) {
                int resolveCount = 0;
                for (int y = 0; y < map.getYSize(); y++) {
                    for (int x = 0; x < map.getXSize(); x++) {
                        Point p = new Point(x, y);
                        char c = map.getChar(p);
                        if (c == '.') {
                            Character resolved = resolveChar(map, p);
                            if (resolved != null) {
                                map.setChar(p, resolved);
                                resolveCount++;
                            }
                        }
                    }
                }
                if(resolveCount == 0) {
                    break;
                }
            }

            System.out.println(getResult(map));
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    private static long getResult(AdventMap map) {
        long count = 0;
        for (int y = 0; y < map.getYSize(); y++) {
            for (int x = 0; x < map.getXSize(); x++) {
                Point p = new Point(x, y);
                char c = map.getChar(p);
                if (c != '.' && c != '#') {
                    count += getMicroseconds(c)*(1 + y + 1000L*x);
                }
            }
        }
        return count;
    }

    private static long getMicroseconds(char c) {
        return switch(c) {
            case '|' -> 2;
            case '-' -> 3;
            case 'F' -> 5;
            case '7' -> 7;
            case 'L' -> 11;
            case 'J' -> 13;
            default -> throw new RuntimeException("oups");
        };
    }

    private static Character resolveChar(AdventMap map, Point p) {
        Set<Character> possibleTraces = new HashSet<>(Arrays.asList('|', '-', 'F', '7', 'L', 'J'));
        char upChar = getChar(map, p.x(), p.y()-1);
        if(upChar != '.') {
            if (upChar == '#' || upChar == '-' || upChar == 'L' || upChar == 'J') {
                possibleTraces.remove('|');
                possibleTraces.remove('L');
                possibleTraces.remove('J');
            } else {
                possibleTraces.remove('-');
                possibleTraces.remove('F');
                possibleTraces.remove('7');
            }
        }

        char downChar = getChar(map, p.x(), p.y()+1);
        if(downChar != '.') {
            if (downChar == '#' || downChar == '-' || downChar == '7' || downChar == 'F') {
                possibleTraces.remove('|');
                possibleTraces.remove('F');
                possibleTraces.remove('7');
            } else {
                possibleTraces.remove('-');
                possibleTraces.remove('J');
                possibleTraces.remove('L');
            }
        }

        char leftChar = getChar(map, p.x()-1, p.y());
        if(leftChar != '.') {
            if (leftChar == '#' || leftChar == '|' || leftChar == '7' || leftChar == 'J') {
                possibleTraces.remove('-');
                possibleTraces.remove('7');
                possibleTraces.remove('J');
            } else {
                possibleTraces.remove('|');
                possibleTraces.remove('F');
                possibleTraces.remove('L');
            }
        }

        char rightChar = getChar(map, p.x()+1, p.y());
        if(rightChar != '.') {
            if (rightChar == '#' || rightChar == '|' || rightChar == 'F' || rightChar == 'L') {
                possibleTraces.remove('-');
                possibleTraces.remove('F');
                possibleTraces.remove('L');
            } else {
                possibleTraces.remove('|');
                possibleTraces.remove('7');
                possibleTraces.remove('J');
            }
        }

        if(possibleTraces.size() == 1) {
            return possibleTraces.iterator().next();
        }

        if(possibleTraces.size() == 0) {
            throw new RuntimeException("oups");
        }

        return null;
    }

    private static char getChar(AdventMap map, int x, int y) {
        Character c = map.getChar(x, y);
        if(c == null) {
            return '#';
        }
        return c;
    }


}
