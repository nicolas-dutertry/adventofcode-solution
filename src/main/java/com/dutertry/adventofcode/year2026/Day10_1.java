package com.dutertry.adventofcode.year2026;

import com.dutertry.adventofcode.AdventMap;
import com.dutertry.adventofcode.PathFinder;
import com.dutertry.adventofcode.Point;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class Day10_1 {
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
                long mapScore = getScore(map);
                score = score * mapScore;
            }
            System.out.println(score);

        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    private static long getScore(AdventMap map) {
        long score = 0;
        for(int y = 0; y < map.getYSize(); y++) {
            for(int x = 0; x < map.getXSize(); x++) {
                Point p = new Point(x, y);
                if(map.getChar(p) == '@') {
                    long robotScore = getScore(map, p);
                    score += robotScore;
                }
            }
        }
        return score;
    }

    private static long getScore(AdventMap map, Point robot) {
        Predicate<Point> isEnd = p -> map.getChar(p) == 'S';
        Function<Point, Map<Point, Long>> functionNext =
                point -> map.getFreeNeighbors(point).stream().collect(Collectors.toMap(p -> p, p -> 1L));
        PathFinder.WeightedPath<Point> weightedPath = PathFinder.findAnyBestPath(
                robot,
                isEnd,
                functionNext);
        return weightedPath.path().size()-1;
    }


}
