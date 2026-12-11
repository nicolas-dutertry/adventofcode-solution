package com.dutertry.adventofcode.year2026;

import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day11_1 {
    private static final Pattern PATTERN_ADD = Pattern.compile("acc = acc \\+ ([\\-0-9]+)( if acc ([<>]) ([\\-0-9]+))?");
    private static final Pattern PATTERN_REMOVE = Pattern.compile("acc = ([\\-0-9]+) - acc( if acc ([<>]) ([\\-0-9]+))?");
    private static final long INITIAL_VALUE = 2026L;

    private record Instruction(boolean add, long number, String ifSign, long ifNumber) {}

    public static void main(String[] args) {
        try {
            List<String> lines = AdventUtils.getLines(11);
            long acc = INITIAL_VALUE;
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
                acc = apply(instruction, acc);
            }
            System.out.println(acc);
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    private static long apply(Instruction instruction, long acc) {
        if(instruction.ifSign() != null) {
            if(instruction.ifSign().equals(">")) {
                if(acc <= instruction.ifNumber()) {
                    return acc;
                }
            } else if(instruction.ifSign().equals("<")) {
                if(acc >= instruction.ifNumber()) {
                    return acc;
                }
            } else {
                throw new RuntimeException("oups");
            }
        }

        if(instruction.add()) {
            return acc + instruction.number();
        } else {
            return instruction.number() - acc;
        }
    }
}
