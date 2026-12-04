package com.dutertry.adventofcode.year2026;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Day2_1 {
    private static final String PATTERN = "roygbvroygbv";

    public static void main(String[] args) {

        try {
            String commands = AdventUtils.getString(2);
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
