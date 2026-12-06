package com.dutertry.adventofcode.year2026;

import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.function.LongFunction;

public class Day5_1 {
    public static void main(String[] args) {

        try {
            String line = AdventUtils.getString(5);
            String[] parts = StringUtils.split(line);
            List<LongFunction<Long>> buttons = new ArrayList<>();
            for(String part : parts) {
                buttons.add(getFunction(part.substring(1, part.length()-1)));
            }

            Set<Long> numbers = new HashSet<>();

            List<List<LongFunction<Long>>> allFunctions = new ArrayList<>();
            List<List<LongFunction<Long>>> chosenFunctions = new ArrayList<>();
            chosenFunctions.add(new LinkedList<>());
            for(int i = 0; i < 3; i++) {
                chosenFunctions =
                        addPress(buttons, chosenFunctions);
                allFunctions.addAll(chosenFunctions);
            }

            eval(allFunctions, numbers);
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
        if(button.startsWith("*")) {
            long value = Long.parseLong(button.substring(1));
            return l -> l * value;
        } else if(button.startsWith("/")) {
            long value = Long.parseLong(button.substring(1));
            return l -> l / value;
        } else if(button.contains("->")) {
            String[] parts = StringUtils.split(button, "->");
            return l -> Long.parseLong(Long.toString(l).replace(parts[0], parts[1]));
        } else if(button.equals("oct")) {
            return l -> Long.parseLong(Long.toString(l, 8));
        } else if(button.equals("bksp")) {
            return l -> l / 10;
        } else {
            long value = Long.parseLong(button);
            return l -> l * 10 + value;
        }
    }
}
