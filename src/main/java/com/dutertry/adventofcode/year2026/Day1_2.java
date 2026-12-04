package com.dutertry.adventofcode.year2026;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Day1_2 {
    public static void main(String[] args) {

        try {
            List<String> lines = AdventUtils.getLines(1);
            Map<Long, Integer> idMap = new HashMap<>();
            for(String line : lines) {
                long id = Long.parseLong(line);
                idMap.compute(id, (k,v) -> (v == null) ? 1 : v+1);
            }

            List<Map.Entry<Long, Integer>> list = new ArrayList<>(idMap.entrySet());
            list.sort((e1, e2) -> e1.getValue() - e2.getValue());
            System.out.println(list.get(0).getKey() * list.get(1).getKey() * list.get(2).getKey());

        } catch(IOException e) {
            e.printStackTrace();
        }
    }

}
