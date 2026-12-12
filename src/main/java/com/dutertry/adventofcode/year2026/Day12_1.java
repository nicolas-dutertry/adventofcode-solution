package com.dutertry.adventofcode.year2026;

import com.dutertry.adventofcode.AdventMap;
import com.dutertry.adventofcode.LongPoint;
import com.dutertry.adventofcode.PathFinder;
import com.dutertry.adventofcode.Point;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public class Day12_1 {
    private static final int SIZE = 19;
    private record Room(String name, List<String> firstMap, List<String> secondMap) {}
    private record ExitTarget(LongPoint point, long stepCount) {}
    private record ExtendedRoom(String name, Map<LongPoint, List<ExitTarget>> exitConnections) {}

    public static void main(String[] args) {
        try {
            List<String> lines = AdventUtils.getLines(12);
            Map<String, Room> rooms = new LinkedHashMap<>();
            String roomName = null;
            List<String> firstMap = null;
            List<String> secondMap = null;
            for(String line : lines) {
                if(line.startsWith("Room \"")) {
                    if(roomName != null) {
                        rooms.put(roomName, new Room(roomName, firstMap, secondMap));
                    }

                    roomName = line.substring(6, 7);
                    firstMap = null;
                    secondMap = null;
                    continue;
                }

                if(line.isBlank()) {
                    if(roomName == null) {
                        throw new RuntimeException(("oups"));
                    }

                    if(firstMap == null) {
                        firstMap = new ArrayList<>();
                        secondMap = null;
                    } else if(secondMap == null) {
                        secondMap = new ArrayList<>();
                    }
                    continue;
                }

                if(secondMap != null) {
                    secondMap.add(line);
                } else {
                    firstMap.add(line);
                }
            }
            rooms.put(roomName, new Room(roomName, firstMap, secondMap));

            Map<String, ExtendedRoom> extendedRoomMap = new HashMap<>();
            fillExtendedRooms(rooms, extendedRoomMap);
            for(int i = 1; i < 10; i++) {
                fillExtendedRooms(rooms, extendedRoomMap, i);
            }

            ExtendedRoom t9 = extendedRoomMap.get("T9");
            Map<LongPoint, List<ExitTarget>> exitConnections = t9.exitConnections();
            long minSteps = Long.MAX_VALUE;
            long finalSize = getSize(9);
            for(Map.Entry<LongPoint, List<ExitTarget>> entry : exitConnections.entrySet()) {
                LongPoint start = entry.getKey();
                if(start.x() == 0L) {
                    for (ExitTarget target : entry.getValue()) {
                        if(target.point.x() == finalSize-1 && minSteps > target.stepCount()) {
                            minSteps = target.stepCount();
                        }
                    }
                }
            }
            System.out.println(minSteps);
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    private static int getStepsCount(AdventMap map, Point p1, Point p2) {
        List<Point> points = map.getBestPath(p1, p2);
        if(points == null) {
            return -1;
        }
        return points.size()-1;
    }

    private static void fillExtendedRooms(Map<String, Room> rooms, Map<String, ExtendedRoom> extendedRoomMap) {
        for(Map.Entry<String, Room> entry : rooms.entrySet()) {
            Room room = entry.getValue();
            AdventMap map = new AdventMap(room.secondMap());
            List<Point> exitPoints = List.of(
                    new Point(0, (SIZE - 1) / 2),
                    new Point((SIZE - 1) / 2, SIZE - 1),
                    new Point((SIZE - 1) / 2, 0),
                    new Point(SIZE - 1, (SIZE - 1) / 2)
            );

            Map<LongPoint, List<ExitTarget>> exitConnections = new HashMap<>();
            for (int i = 0; i < exitPoints.size(); i++) {
                Point p1 = exitPoints.get(i);
                for (int j = i + 1; j < exitPoints.size(); j++) {
                    Point p2 = exitPoints.get(j);
                    int stepsCount = getStepsCount(map, p1, p2);
                    if (stepsCount > 0) {
                        addConnection(exitConnections, new LongPoint(p1.x(), p1.y()), new LongPoint(p2.x(), p2.y()), stepsCount);
                        addConnection(exitConnections, new LongPoint(p2.x(), p2.y()), new LongPoint(p1.x(), p1.y()), stepsCount);
                    }
                }
            }
            extendedRoomMap.put(room.name() + "0", new ExtendedRoom(room.name, exitConnections));
        }
    }

    private static void addConnection(Map<LongPoint, List<ExitTarget>> exitConnections, LongPoint src, LongPoint target, long stepCount) {
        exitConnections.compute(new LongPoint(src.x(),src.y()),
                (k, v) -> {
                    if(v == null) {
                        v = new LinkedList<>();
                    }
                    v.add(new ExitTarget(new LongPoint(target.x(), target.y()), stepCount));
                    return v;
                });
    }

    private static void fillExtendedRooms(Map<String, Room> rooms, Map<String, ExtendedRoom> extendedRoomMap, int level) {
        long size = getSize(level);
        long blockSize = getSize(level-1);
        for(Map.Entry<String, Room> entry : rooms.entrySet()) {
            Room room = entry.getValue();
            AdventMap map = new AdventMap(room.firstMap());
            Map<LongPoint, ExtendedRoom> connectionPointMap = new HashMap<>();
            for(int y = 0; y < map.getYSize(); y++) {
                for(int x = 0; x < map.getXSize(); x++) {
                    String roomName = Character.toString(map.getChar(x,y));
                    ExtendedRoom extendedRoom = extendedRoomMap.get(roomName + (level-1));
                    Map<LongPoint, List<ExitTarget>> newExitConnections = new HashMap<>();
                    Set<LongPoint> newPoints = new HashSet<>();
                    for(Map.Entry<LongPoint, List<ExitTarget>> entryConnection : extendedRoom.exitConnections().entrySet()) {
                        LongPoint src = entryConnection.getKey();
                        LongPoint newSrc = new LongPoint(src.x() + x * blockSize, src.y() + y * blockSize);
                        List<ExitTarget> targets = entryConnection.getValue();
                        List<ExitTarget> newTargets = new LinkedList<>();
                        for(ExitTarget target : targets) {
                            long stepCount = target.stepCount();
                            LongPoint newTarget = new LongPoint(target.point.x() + x * blockSize, target.point.y() + y * blockSize);
                            newTargets.add(new ExitTarget(newTarget, stepCount));
                            newPoints.add(newTarget);
                        }
                        newExitConnections.put(newSrc, newTargets);
                        newPoints.add(newSrc);
                    }
                    ExtendedRoom newExtendedRoom =  new ExtendedRoom(roomName, newExitConnections);
                    for(LongPoint newPoint : newPoints) {
                        connectionPointMap.put(newPoint, newExtendedRoom);
                    }
                }
            }

            List<LongPoint> exitPoints = getExitPoints(connectionPointMap, size);

            Map<LongPoint, List<ExitTarget>> exitConnections = new HashMap<>();
            for(int i = 0; i < exitPoints.size(); i++) {
                LongPoint p1 = exitPoints.get(i);
                for(int j = i+1; j < exitPoints.size(); j++) {
                    LongPoint p2 = exitPoints.get(j);
                    long stepsCount = getStepsCount(connectionPointMap, p1, p2, size);
                    if(stepsCount > 0) {
                        addConnection(exitConnections, new LongPoint(p1.x(), p1.y()), new LongPoint(p2.x(), p2.y()), stepsCount);
                        addConnection(exitConnections, new LongPoint(p2.x(), p2.y()), new LongPoint(p1.x(), p1.y()), stepsCount);
                    }
                }
            }
            extendedRoomMap.put(room.name() + level, new ExtendedRoom(room.name, exitConnections));
        }
    }

    private static List<LongPoint> getExitPoints(Map<LongPoint, ExtendedRoom> connectionPointMap, long size) {
        Set<LongPoint> exitPoints = new HashSet<>();
        for(LongPoint p : connectionPointMap.keySet()) {
            if(isEdge(p, size)) {
                exitPoints.add(p);
            }
        }
        return new ArrayList<>(exitPoints);
    }

    private static long getSize(int level) {
        long size = SIZE;
        for(int i = 0; i < level; i++) {
            size = size * SIZE;
        }
        return size;
    }

    private static boolean isEdge(LongPoint point, long size) {
        if(point.x() == 0 || point.x() == size-1) {
            return true;
        }
        if(point.y() == 0 || point.y() == size-1) {
            return true;
        }
        return false;
    }

    private static long getStepsCount(Map<LongPoint, ExtendedRoom> connectionPointMap, LongPoint p1, LongPoint p2, long size) {
        Function<LongPoint, Map<LongPoint, Long>> nextStatesFunction = p -> {
            Map<LongPoint, Long> nextStates = new HashMap<>();

            List<LongPoint> neighbors = List.of(
                    new LongPoint(p.x(), p.y()-1),
                    new LongPoint(p.x(), p.y()+1),
                    new LongPoint(p.x()-1, p.y()),
                    new LongPoint(p.x()+1, p.y()));

            for(LongPoint neighbor : neighbors) {
                ExtendedRoom room = connectionPointMap.get(neighbor);
                if(room != null) {
                    List<ExitTarget> targets = room.exitConnections().get(neighbor);
                    for(ExitTarget target : targets) {
                        nextStates.put(target.point(), target.stepCount() + 1);
                    }
                }
            }

            return nextStates;
        };

        long xStart = p1.x();
        long yStart = p1.y();
        if(xStart == 0) {
            xStart = -1;
        } else if(xStart == size-1) {
            xStart = size;
        } else if(yStart == 0) {
            yStart = -1;
        } else if(yStart == size -1) {
            yStart = size;
        } else {
            throw new RuntimeException("oups");
        }
        LongPoint start = new LongPoint(xStart, yStart);

        PathFinder.WeightedPath<LongPoint> path = PathFinder.findAnyBestPath(start, p2, nextStatesFunction);
        if(path == null) {
            return -1;
        }
        return path.weight()-1;
    }
}
