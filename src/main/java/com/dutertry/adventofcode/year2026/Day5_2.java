package com.dutertry.adventofcode.year2026;

import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.function.LongFunction;

public class Day5_2 {
    public static void main(String[] args) {

        try {
            String line = AdventUtils.getString(5);
            String[] parts = StringUtils.split(line);
            List<LongFunction<Long>> buttons = new ArrayList<>();
            for(String part : parts) {
                buttons.add(getFunction(part.substring(1, part.length()-1)));
            }

            Set<Long> numbers = new HashSet<>();
            numbers.add(0L);

            Set<Long> newValues = new HashSet<>(numbers);

            while(!newValues.isEmpty()) {
                newValues = getNewValues(newValues, buttons);
                newValues.removeAll(numbers);
                numbers.addAll(newValues);
            }

            System.out.println(numbers.stream().mapToLong(l->l).sum());

        } catch(IOException e) {
            e.printStackTrace();
        }
    }

    private static void eval(List<List<LongFunction<Long>>> allFunctions, Set<Long> results) {
        for (List<LongFunction<Long>> functions : allFunctions) {
            results.add(eval(functions));
        }
    }

    private static long eval(List<LongFunction<Long>> functions) {
        long value = 0;
        for (LongFunction<Long> function : functions) {
            value = function.apply(value);
        }
        return value;
    }

    private static List<List<LongFunction<Long>>> addPress(List<LongFunction<Long>> buttons,
                                 List<List<LongFunction<Long>>> chosenFunctions) {
        List<List<LongFunction<Long>>> newchosenFunctions = new LinkedList<>();
        for(List<LongFunction<Long>> functions : chosenFunctions) {
            for(LongFunction<Long> button : buttons) {
                List<LongFunction<Long>> newlist = new ArrayList<>(functions);
                newlist.add(button);
                newchosenFunctions.add(newlist);
            }
        }
        return newchosenFunctions;
    }

    private static LongFunction<Long> getFunction(String button) {
        LongFunction<Long> function;
        if(button.startsWith("*")) {
            long value = Long.parseLong(button.substring(1));
            function = l -> l * value;
        } else if(button.startsWith("/")) {
            long value = Long.parseLong(button.substring(1));
            function = l -> l / value;
        } else if(button.contains("->")) {
            String[] parts = StringUtils.split(button, "->");
            function = l -> Long.parseLong(Long.toString(l).replace(parts[0], parts[1]));
        } else if(button.equals("oct")) {
            function = l -> Long.parseLong(Long.toString(l, 8));
        } else if(button.equals("bksp")) {
            function = l -> l / 10;
        } else {
            long value = Long.parseLong(button);
            function = l -> l * 10 + value;
        }

        return l -> {
            long newValue = function.apply(l);
            if(newValue > 9999) {
                return l;
            }
            return newValue;
        };
    }

    public static Set<Long> getNewValues(Set<Long> values, List<LongFunction<Long>> buttons) {
        Set<Long> newValues = new HashSet<>();
        for(LongFunction<Long> button : buttons) {
            for(long value : values) {
                newValues.add(button.apply(value));
            }
        }
        return newValues;
    }
}
