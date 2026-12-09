package com.dutertry.adventofcode.year2026;

import com.dutertry.adventofcode.AdventMap;
import com.dutertry.adventofcode.Pair;
import com.dutertry.adventofcode.Point;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Day9_2 {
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

            List<Set<Point>> clusters = new LinkedList<>();
            for (int y = 0; y < map.getYSize(); y++) {
                for (int x = 0; x < map.getXSize(); x++) {
                    Point p = new Point(x, y);
                    char c = map.getChar(p);
                    if (c == '.' && !isInCluster(map, p, clusters)) {
                        Set<Point> cluster = getCluster(map, p);
                        clusters.add(cluster);
                    }
                }
            }

            while(true) {
                boolean single = false;
                Iterator<Set<Point>> itCluster = clusters.iterator();
                while(itCluster.hasNext()) {
                    Set<Point> cluster = itCluster.next();
                    List<Map<Point, Character>> possibilities = getCusterPossibilities(map, cluster);
                    Iterator<Map<Point, Character>> it = possibilities.iterator();
                    while (it.hasNext()) {
                        Map<Point, Character> possibility = it.next();
                        if (isLoop(map, possibility)) {
                            it.remove();
                        }
                    }
                    if(possibilities.size() == 1) {
                        single = true;
                        Map<Point, Character> possibility = possibilities.get(0);
                        for(Map.Entry<Point, Character> entry : possibility.entrySet()) {
                            map.setChar(entry.getKey(), entry.getValue());
                        }
                        itCluster.remove();
                    }
                }
                if(!single) {
                    break;
                }
            }

            List<Map<Point, Character>> possibilities = getCusterPossibilities(map, clusters.get(0));

            int unobstructed = countUnobstructed(map);
            for(Map<Point, Character> possibility : possibilities) {
                AdventMap m2 = map.cloneMap();
                for(Map.Entry<Point, Character> entry : possibility.entrySet()) {
                    m2.setChar(entry.getKey(), entry.getValue());
                }

                Point p = new Point(1, 0);

                LinkedHashSet<Point> path = new LinkedHashSet<>();
                path.add(p);

                while(true) {
                    Point last = path.getLast();
                    Pair<Point> pair = getConnectedPoints(last, getChar(map, possibility, last.x(), last.y()));
                    Point next = pair.getFirst();
                    if(path.contains(next)) {
                        next = pair.getSecond();
                    }
                    if(path.contains(next)) {
                        break;
                    }
                    if(getChar(map, possibility, next.x(), next.y()) == '.') {
                        throw new RuntimeException("oups");
                    }
                    path.add(next);
                }

                if(path.size() == unobstructed) {
                    System.out.println(getResult(m2));
                }
            }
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

    private static int countUnobstructed(AdventMap map) {
        int count = 0;
        for (int y = 0; y < map.getYSize(); y++) {
            for (int x = 0; x < map.getXSize(); x++) {
                Point p = new Point(x, y);
                char c = map.getChar(p);
                if (c != '#') {
                    count ++;
                }
            }
        }
        return count;
    }

    private static boolean isLoop(AdventMap map, Map<Point, Character> possibility) {
        for(Map.Entry<Point, Character> entry: possibility.entrySet()) {
            Point p = entry.getKey();
            char c = entry.getValue();
            if(isLoop(map, possibility, p)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isLoop(AdventMap map, Map<Point, Character> possibility, Point p) {
        LinkedHashSet<Point> path = new LinkedHashSet<>();
        path.add(p);

        while(true) {
            Point last = path.getLast();
            Pair<Point> pair = getConnectedPoints(last, getChar(map, possibility, last.x(), last.y()));
            Point next = pair.getFirst();
            if(path.contains(next)) {
                next = pair.getSecond();
            }
            if(path.contains(next)) {
                return true;
            }
            if(getChar(map, possibility, next.x(), next.y()) == '.') {
                return false;
            }
            path.add(next);
        }

    }

    private static Pair<Point> getConnectedPoints(Point p, char c) {
        return switch(c) {
            case '|' -> new Pair<>(new Point(p.x(), p.y()-1), new Point(p.x(), p.y()+1));
            case '-' -> new Pair<>(new Point(p.x()-1, p.y()), new Point(p.x()+1, p.y()));
            case 'F' -> new Pair<>(new Point(p.x(), p.y()+1), new Point(p.x()+1, p.y()));
            case '7' -> new Pair<>(new Point(p.x(), p.y()+1), new Point(p.x()-1, p.y()));
            case 'L' -> new Pair<>(new Point(p.x(), p.y()-1), new Point(p.x()+1, p.y()));
            case 'J' -> new Pair<>(new Point(p.x(), p.y()-1), new Point(p.x()-1, p.y()));
            default -> throw new RuntimeException("oups");
        };
    }

    private static List<Map<Point, Character>> getCusterPossibilities(AdventMap map, Set<Point> cluster) {
        List<Map<Point, Character>> possibilities = new LinkedList<>();
        possibilities.add(new HashMap<>());
        for(Point p : cluster) {
            List<Map<Point, Character>> newpossibilities = new LinkedList<>();
            for(Map<Point, Character> resolved : possibilities) {
                Set<Character> possibleChars = getPossibleChars(map, resolved, p);
                for(char c : possibleChars) {
                    Map<Point, Character> newpossibility = new HashMap<>(resolved);
                    newpossibility.put(p, c);
                    newpossibilities.add(newpossibility);
                }
            }
            possibilities = newpossibilities;
        }
        return possibilities;
    }

    private static boolean isInCluster(AdventMap map, Point p, List<Set<Point>> clusters) {
        for(Set<Point> cluster: clusters) {
            if(cluster.contains(p)) {
                return true;
            }
        }
        return false;
    }

    private static Set<Point> getCluster(AdventMap map, Point p) {
        Set<Point> cluster = new HashSet<>();
        cluster.add(p);
        fillCluster(map, p, cluster);
        return cluster;
    }

    private static void fillCluster(AdventMap map, Point p, Set<Point> cluster) {
        Set<Point> neighbors = map.getNeighbors(p);
        for(Point neighbor : neighbors) {
            if (map.getChar(neighbor) == '.' && !cluster.contains(neighbor)) {
                cluster.add(neighbor);
                fillCluster(map, neighbor, cluster);
            }
        }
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

    private static Set<Character> getPossibleChars(AdventMap map, Map<Point, Character> resolved, Point p) {
        Set<Character> possibleTraces = new HashSet<>(Arrays.asList('|', '-', 'F', '7', 'L', 'J'));
        char upChar = getChar(map, resolved, p.x(), p.y()-1);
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

        char downChar = getChar(map, resolved, p.x(), p.y()+1);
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

        char leftChar = getChar(map, resolved, p.x()-1, p.y());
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

        char rightChar = getChar(map, resolved, p.x()+1, p.y());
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

        return possibleTraces;
    }

    private static char getChar(AdventMap map, Map<Point, Character> resolved, int x, int y) {
        Character c = map.getChar(x, y);
        if(c == null) {
            return '#';
        }
        if(c == '.' && resolved != null) {
            Character stateChar = resolved.get(new Point(x, y));
            if(stateChar != null) {
                c = stateChar;
            }
        }
        return c;
    }


}
