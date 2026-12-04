package com.dutertry.adventofcode.year2026;

import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Day4_1 {
    public static void main(String[] args) {

        try {
            List<String> lines = AdventUtils.getLines(4);
            int count = 0;
            for(String barcode : lines) {
                if(StringUtils.containsOnly(barcode, '?')) {
                    count++;
                } else {
                    Set<String> possibleBarCodes = getPossibleBarCodes(barcode);
                    int min = Integer.MAX_VALUE;
                    for(String possibleBarCode : possibleBarCodes) {
                        int i = getMinInstructions(possibleBarCode);
                        if(i < min) {
                            min = i;
                        }
                    }
                    count += min;
                }
            }
            System.out.println(count);
        } catch(IOException e) {
            e.printStackTrace();
        }
    }

    public static int getMinInstructions(String barcode) {
        for(int i = 1; i < barcode.length()+1; i++) {
            String pattern = barcode.substring(0, i);
            if(isAcceptablePattern(barcode, pattern)) {
                return i;
            }
        }
        throw new RuntimeException("oups");
    }

    public static boolean isAcceptablePattern(String barcode, String pattern) {
        StringBuilder builder = new StringBuilder(pattern);
        while(builder.length() < barcode.length()) {
            builder.append(pattern);
        }
        return builder.toString().startsWith(barcode);
    }

    public static Set<String> getPossibleBarCodes(String barcode) {
        if(!barcode.contains("?")) {
            return Collections.singleton(barcode);
        }
        Set<String> possibleBarCodes = new HashSet<>();
        int index = barcode.indexOf('?');
        String colors = StringUtils.remove(barcode, '?');
        for(int i = 0; i < colors.length(); i++) {
            char c = colors.charAt(i);
            String newCode = barcode.substring(0, index) + c + barcode.substring(index+1);
            possibleBarCodes.addAll(getPossibleBarCodes(newCode));
        }
        return possibleBarCodes;
    }

}
