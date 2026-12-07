package com.dutertry.adventofcode.year2026;

import com.dutertry.adventofcode.Gauss;
import com.dutertry.adventofcode.Point;

import java.io.IOException;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Day7_2 {
    private static final Pattern PATTERN_CONST = Pattern.compile("([A-Z0-9]+) is at ([0-9]+),([0-9]+)");
    private static final Pattern PATTERN_BETWEEN = Pattern.compile("([A-Z0-9]+) is between ([A-Z0-9]+) and ([A-Z0-9]+)");
    private static final Pattern PATTERN_FROM = Pattern.compile("([A-Z0-9]+) is ([\\-+0-9]+),([\\-+0-9]+) from ([A-Z0-9]+)");

    private record Instruction(Map<String, Double> itemCoeff, Point constant) {}

    public static void main(String[] args) {
        try {
            List<String> lines = AdventUtils.getLines(7);
            List<Instruction> instructions = new LinkedList<>();
            for(String line : lines) {
                Matcher matcher = PATTERN_CONST.matcher(line);
                if(matcher.matches()) {
                    String item = matcher.group(1);
                    int x = Integer.parseInt(matcher.group(2));
                    int y = Integer.parseInt(matcher.group(3));
                    instructions.add(new Instruction(
                            Map.of(
                                item, 1d
                            ),
                            new Point(x, y)));
                    continue;
                }

                matcher = PATTERN_BETWEEN.matcher(line);
                if(matcher.matches()) {
                    String item = matcher.group(1);
                    String item1 = matcher.group(2);
                    String item2 = matcher.group(3);
                    instructions.add(new Instruction(
                            Map.of(
                                item, 2d,
                                item1, -1d,
                                item2, -1d
                            ),
                            new Point(0, 0)));
                    continue;
                }

                matcher = PATTERN_FROM.matcher(line);
                if(matcher.matches()) {
                    String item = matcher.group(1);
                    int x = Integer.parseInt(matcher.group(2));
                    int y = Integer.parseInt(matcher.group(3));
                    String item1 = matcher.group(4);
                    instructions.add(new Instruction(
                            Map.of(
                                item, 1d,
                                item1, -1d
                            ),
                            new Point(x, y)));
                    continue;
                }
                throw new RuntimeException("oups");
            }
            List<String> itemList = instructions.stream().map(i -> i.itemCoeff().keySet())
                    .flatMap(Collection::stream).distinct().collect(Collectors.toList());
            long x = solve(instructions, itemList, true);
            long y = solve(instructions, itemList, false);

            System.out.println(x + "," + y);

        } catch(IOException e) {
            e.printStackTrace();
        }
    }

    private static long solve(List<Instruction> instructions, List<String> items, boolean x) {
        double[][] coefficians = new double[instructions.size()][];

        for(int i = 0; i < instructions.size(); i++) {
            Instruction instruction = instructions.get(i);
            coefficians[i] = getCoeff(instruction, items, x);
        }

        Gauss.elimination(coefficians);

        int searchedIndex = items.indexOf("X");
        for(double[] coeff : coefficians) {
            if(coeff[searchedIndex] >= 1e-10) {
                return (long)coeff[items.size()];
            }
        }
        throw new RuntimeException("oups");
    }

    private static double[] getCoeff(Instruction instruction, List<String> items, boolean x) {
        double[] coeff = new double[items.size()+1];
        for(Map.Entry<String, Double> entry : instruction.itemCoeff().entrySet()) {
            String item = entry.getKey();
            double c = entry.getValue();
            coeff[items.indexOf(item)] = c;
        }

        coeff[items.size()] = x ? instruction.constant.x() : instruction.constant.y();
        return coeff;
    }
}
