package com.dutertry.adventofcode.year2026;

import java.io.IOException;
import java.util.List;

public class Day4_2 {
    public static void main(String[] args) {

        try {
            List<String> lines = AdventUtils.getLines(4);
            String barcode = String.join("", lines);

            for(int len = 1; len < barcode.length()+1; len++) {
                String pattern = barcode.substring(0, len);
                int index = len;
                while(index < barcode.length()) {
                    int endIndex = Math.min(index+len, barcode.length());
                    String chunk = barcode.substring(index, endIndex);
                    pattern = resolvePattern(pattern, chunk);
                    if(pattern == null) {
                        break;
                    }
                    index = endIndex;
                }
                if(pattern != null) {
                    System.out.println(len);
                    break;
                }
            }
        } catch(IOException e) {
            e.printStackTrace();
        }
    }

    public static String resolvePattern(String pattern, String chunk) {
        StringBuilder newPattern = new StringBuilder();
        for(int i = 0; i < chunk.length(); i++) {
            char pc = pattern.charAt(i);
            char cc = chunk.charAt(i);
            char newChar = pc;
            if(pc == '?' && cc != '?') {
                newChar = cc;
            } else if(pc != '?' && cc != '?' && pc != cc) {
                return null;
            }
            newPattern.append(newChar);
        }
        if(pattern.length() > chunk.length()) {
            newPattern.append(pattern.substring(chunk.length()));
        }
        return newPattern.toString();
    }

}
