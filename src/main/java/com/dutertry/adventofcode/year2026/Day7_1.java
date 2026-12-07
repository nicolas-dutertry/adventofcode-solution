package com.dutertry.adventofcode.year2026;

import com.dutertry.adventofcode.Point;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Day7_1 {
    public static void main(String[] args) {

        try {
            List<String> lines = AdventUtils.getLines(7);
            Map<String, String> instructionMap = new HashMap<>();
            for(String line : lines) {
                String[] parts = StringUtils.split(line);
                String item = parts[0];
                String instruction = line.substring(item.length()).trim();
                instructionMap.put(item, instruction);
            }

            Map<String, Point> resolvedItems = new HashMap<>();
            Point p = resolve("SHOVEL", instructionMap, resolvedItems);
            System.out.println(p.x() + "," + p.y());
        } catch(IOException e) {
            e.printStackTrace();
        }
    }

    private static Point resolve(String item, Map<String, String> instructionMap, Map<String, Point> resolvedItems) {
        if(resolvedItems.containsKey(item)) {
            return resolvedItems.get(item);
        }

        String instruction = instructionMap.get(item);
        if(instruction.startsWith("is at")) {
            String coord = instruction.substring(6);
            String[] parts = StringUtils.split(coord, ",");
            Point p = new Point(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
            resolvedItems.put(item, p);
            return p;
        } else if(instruction.startsWith("is between")) {
            String s = instruction.substring(11);
            String[] parts = StringUtils.split(s, "and");
            String item1 = parts[0].trim();
            String item2 = parts[1].trim();
            Point p1 = resolve(item1, instructionMap, resolvedItems);
            Point p2 = resolve(item2, instructionMap, resolvedItems);
            Point p = new Point((p1.x()+p2.x())/2, (p1.y()+p2.y())/2);
            resolvedItems.put(item, p);
            return p;
        } else {
            String[] parts = StringUtils.split(instruction);
            String coord = parts[1].trim();
            String item1 = parts[3].trim();
            parts = StringUtils.split(coord, ",");
            Point pc = new Point(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
            Point p1 = resolve(item1, instructionMap, resolvedItems);
            Point p = new Point(p1.x()+pc.x(), p1.y()+pc.y());
            resolvedItems.put(item, p);
            return p;
        }
    }
}
