package com.dutertry.adventofcode.year2026;

import com.dutertry.adventofcode.AdventMap;
import com.dutertry.adventofcode.Direction;
import com.dutertry.adventofcode.PathFinder;
import com.dutertry.adventofcode.Point;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class Day10_2 {

    public static void main(String[] args) {
        try {
            List<String> lines = AdventUtils.getLines(10);
            List<String> subLines = new ArrayList<>();
            List<AdventMap> maps = new ArrayList<>();
            for(String line : lines) {
                if(StringUtils.isBlank(line)) {
                    AdventMap map = new AdventMap(subLines);
                    maps.add(map);
                    subLines = new ArrayList<>();
                    continue;
                }
                subLines.add(line);
            }
            if(!subLines.isEmpty()) {
                AdventMap map = new AdventMap(subLines);
                maps.add(map);
            }

            long score = 1;
            for(AdventMap map : maps) {
                Map<Point, Long> distances = getDistances(map);
                int maxRobotScore = getMaxRobotScore(map);
                for(int max = maxRobotScore; max < Integer.MAX_VALUE; max++) {
                    long mapScore = getScore(map, distances, max);
                    if(mapScore != -1) {
                        score = score * mapScore;
                        break;
                    }
                }
            }
            System.out.println(score);

        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    private static int getMaxRobotScore(AdventMap map) {
        int score = 0;
        for(int y = 0; y < map.getYSize(); y++) {
            for(int x = 0; x < map.getXSize(); x++) {
                Point p = new Point(x, y);
                if(map.getChar(p) == '@') {
                    int robotScore = getRobotScore(map, p);
                    score = Math.max(score, robotScore);
                }
            }
        }
        return score;
    }

    private static int getRobotScore(AdventMap map, Point robot) {
        Predicate<Point> isEnd = p -> map.getChar(p) == 'S';
        Function<Point, Map<Point, Long>> functionNext =
                point -> map.getFreeNeighbors(point).stream().collect(Collectors.toMap(p -> p, p -> 1L));
        PathFinder.WeightedPath<Point> weightedPath = PathFinder.findAnyBestPath(
                robot,
                isEnd,
                functionNext);
        return (int)weightedPath.path().size()-1;
    }

    private static long getScore(AdventMap map, Map<Point, Long> distances, int max) {
        List<Point> robots = new ArrayList<>();
        for(int y = 0; y < map.getYSize(); y++) {
            for(int x = 0; x < map.getXSize(); x++) {
                Point p = new Point(x, y);
                if(map.getChar(p) == '@') {
                    robots.add(p);
                }
            }
        }
        return getScore(map, distances, robots, max);
    }

    private static long getScore(AdventMap map, Map<Point, Long> distances, List<Point> robots, int max) {
        Predicate<List<Point>> isEnd = points -> {
            for(Point p : points) {
                if(map.getChar(p) != 'S') {
                    return false;
                }
            }
            return true;
        };

        BiFunction<List<Point>, Integer, Set<List<Point>>> functionNext = (points, length) -> {
            Set<List<Point>> nextStates = new HashSet<>();
            for(Direction direction : Direction.values()) {
                List<Point> newState = new ArrayList<>(points.size());
                boolean excluded = false;
                for (Point point : points) {
                    Point nextPoint = direction.move(point);
                    Character nextChar = map.getChar(nextPoint);
                    if (nextChar == null || nextChar == '#') {
                        nextPoint = point;
                    }
                    newState.add(nextPoint);
                    if(length + distances.get(nextPoint) > max) {
                        excluded = true;
                    }
                }

                if(!excluded && !newState.equals(points)) {
                    nextStates.add(newState);
                }
            }
            return nextStates;
        };
        return getBestPathLength(
                robots,
                isEnd,
                functionNext);
    }

    private static Map<Point, Long> getDistances(AdventMap map) {
        Map<Point, Long> distances = new HashMap<>();
        for(int y = 0; y < map.getYSize(); y++) {
            for(int x = 0; x < map.getXSize(); x++) {
                Point p = new Point(x, y);
                if(map.getChar(p) != '#') {
                    long distance = getDistance(map, p);
                    distances.put(p, distance);
                }
            }
        }
        return distances;
    }

    private static long getDistance(AdventMap map, Point robot) {
        if(map.getChar(robot) == 'S') {
            return 0;
        }
        Predicate<Point> isEnd = p -> map.getChar(p) == 'S';
        Function<Point, Map<Point, Long>> functionNext =
                point -> map.getFreeNeighbors(point).stream().collect(Collectors.toMap(p -> p, p -> 1L));
        PathFinder.WeightedPath<Point> weightedPath = PathFinder.findAnyBestPath(
                robot,
                isEnd,
                functionNext);
        if(weightedPath == null) {
            return -1;
        }
        return weightedPath.path().size()-1;
    }

    public static <State> int getBestPathLength(State start, Predicate<State> isEnd, BiFunction<State, Integer, Set<State>> nextStates) {
        List<State> possibleStates = new LinkedList<>();
        possibleStates.add(start);

        Set<State> visitedStates = new HashSet<>();
        visitedStates.add(start);

        int length = 0;
        while(!possibleStates.isEmpty()) {
            List<State> nextPossibleStates = new LinkedList<>();
            length++;
            for(State state : possibleStates) {
                Set<State> nextStatesList = nextStates.apply(state, length);
                for (State nextState : nextStatesList) {
                    if(!visitedStates.contains(nextState)) {
                        visitedStates.add(nextState);
                        if(isEnd.test(nextState)) {
                            return length;
                        } else {
                            nextPossibleStates.add(nextState);
                        }
                    }
                }
            }
            possibleStates = nextPossibleStates;
        }
        return -1;
    }
}
