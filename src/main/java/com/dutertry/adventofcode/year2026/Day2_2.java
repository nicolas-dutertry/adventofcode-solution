package com.dutertry.adventofcode.year2026;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class Day2_2 {
    private static final String PATTERN = "roygbvroygbv";
    private static final String REVERT = "rvbgyo";

    public static void main(String[] args) {

        try {
            String commands = AdventUtils.getString(2);
            Map<Character, Integer> map = new HashMap<>();
            for(int i = 0; i < commands.length(); i++) {
                char command = commands.charAt(i);
                map.compute(command, (k, v) -> (v == null) ? 1 : v+1);
            }

            StringBuilder builder = new StringBuilder();
            for(int i = 0; i < REVERT.length(); i++){
                char command = REVERT.charAt(i);
                int count = map.getOrDefault(command, 0);
                for(int j = 0; j < count; j++) {
                    builder.append(command);
                }
            }
            commands = builder.toString();

            int position = 0;
            for(int i = 0; i < commands.length(); i++) {
                char command = commands.charAt(i);
                position = getNextPosition(position, command);
            }
            System.out.println(position);

        } catch(IOException e) {
            e.printStackTrace();
        }
    }

    public static int getNextPosition(int position, char to) {
        int realfrom = position % 6;

        for(int i = 1; i < PATTERN.length(); i++) {
            char c = PATTERN.charAt(realfrom+i);
            if(c == to) {
                return position+i;
            }
        }

        throw new RuntimeException("oups");

    }

}
