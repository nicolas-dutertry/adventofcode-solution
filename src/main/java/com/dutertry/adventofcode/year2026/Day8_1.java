package com.dutertry.adventofcode.year2026;

import org.apache.commons.lang3.StringUtils;

public class Day8_1 {
    private static final String SEED = "bvkfpthd";
    private static final int PASSWORD_START = 1392;
    private static final int PASSWORD_LENGTH = 16;

    public static void main(String[] args) {

        try {
            StringBuilder s = new StringBuilder(SEED);
            int step = 1;
            while(s.length() < PASSWORD_START + PASSWORD_LENGTH) {
                String part = s.substring(step-1, step-1+step);
                s.append(StringUtils.reverse(part));
                step++;
            }
            System.out.println(s.substring(PASSWORD_START-1, PASSWORD_START-1+PASSWORD_LENGTH));

        } catch(Exception e) {
            e.printStackTrace();
        }
    }


}
