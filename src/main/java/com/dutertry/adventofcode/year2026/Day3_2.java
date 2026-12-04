package com.dutertry.adventofcode.year2026;

import com.dutertry.adventofcode.AdventMap;

import java.io.IOException;
import java.util.List;

public class Day3_2 {
    public static void main(String[] args) {

        try {
            List<String> lines = AdventUtils.getLines(3);
            AdventMap map = new AdventMap(lines);
            int count = 0;
            for(int y = 0; y < map.getYSize(); y++) {
                for(int x = 0; x < map.getXSize(); x++) {
                    Character c = map.getChar(x, y);
                    if(c == '#') {
                        for(int m = 1; m < map.getYSize(); m++) {
                            for(int n = 0; n < map.getXSize(); n++) {
                                Character c1 = map.getChar(x + n, y+m);
                                Character c2 = map.getChar(x+m, y - n);
                                Character c3 = map.getChar(x + m + n, y - n + m);
                                if (c.equals(c1) && c.equals(c2) && c.equals(c3)) {
                                    count++;
                                }
                            }
                        }
                    }
                }
            }
            System.out.println(count);

        } catch(IOException e) {
            e.printStackTrace();
        }
    }

}
