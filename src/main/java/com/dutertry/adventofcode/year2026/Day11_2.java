package com.dutertry.adventofcode.year2026;

import com.dutertry.adventofcode.Interval;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day11_2 {
    private static final Pattern PATTERN_ADD = Pattern.compile("acc = acc \\+ ([\\-0-9]+)( if acc ([<>]) ([\\-0-9]+))?");
    private static final Pattern PATTERN_REMOVE = Pattern.compile("acc = ([\\-0-9]+) - acc( if acc ([<>]) ([\\-0-9]+))?");
    private static final long INITIAL_VALUE = 2026L;

    private record Instruction(boolean add, long number, String ifSign, long ifNumber) {}

    public static void main(String[] args) {
        try {
            List<String> lines = AdventUtils.getLines(11);
            List<Instruction> instructions = new ArrayList<>();
            for(String line : lines) {
                Matcher matcher = PATTERN_ADD.matcher(line);
                boolean add = true;
                if(!matcher.matches()) {
                    matcher = PATTERN_REMOVE.matcher(line);
                    if(matcher.matches()) {
                        add = false;
                    } else {
                        throw new RuntimeException("oups");
                    }
                }

                long number = Long.parseLong(matcher.group(1));
                String ifSign = null;
                long ifNumber = 0L;
                if(StringUtils.isNotBlank(matcher.group(2))) {
                    ifSign = matcher.group(3);
                    ifNumber = Long.parseLong(matcher.group(4));
                }
                Instruction instruction = new Instruction(add, number, ifSign, ifNumber);
                instructions.add(instruction);
            }

            List<Interval> origins = Collections.singletonList(new Interval(INITIAL_VALUE, INITIAL_VALUE));
            for(int i = instructions.size()-1; i >=0; i--) {
                Instruction instruction = instructions.get(i);
                List<Interval> nextOrigins = new ArrayList<>();
                for(Interval origin : origins) {
                    List<Interval> list = applyInvert(instruction, origin);
                    nextOrigins.addAll(list);
                }
                origins = Interval.mergeAll(nextOrigins);
            }
            System.out.println(origins.stream().mapToLong(Interval::size).sum());
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    private static List<Interval> applyInvert(Instruction instruction, Interval interval) {
        Interval originInterval;
        if(instruction.add()) {
            originInterval = new Interval(interval.min() - instruction.number(), interval.max() - instruction.number());
        } else {
            originInterval = new Interval(instruction.number() - interval.max(), instruction.number() - interval.min());
        }

        if(instruction.ifSign == null) {
            return Collections.singletonList(originInterval);
        }

        if(instruction.ifSign().equals(">")) {
            // if origin > n
            List<Interval> origins = new ArrayList<>();
            origins.addAll(originInterval.remove(new Interval(Long.MIN_VALUE, instruction.ifNumber())));
            origins.addAll(interval.remove(new Interval(instruction.ifNumber()+1, Long.MAX_VALUE)));
            return origins;
        } else if(instruction.ifSign().equals("<")) {
            // if origin < n
            List<Interval> origins = new ArrayList<>();
            origins.addAll(originInterval.remove(new Interval(instruction.ifNumber(), Long.MAX_VALUE)));
            origins.addAll(interval.remove(new Interval(Long.MIN_VALUE, instruction.ifNumber()-1)));
            return origins;
        } else {
            throw new RuntimeException("oups");
        }
    }
}
