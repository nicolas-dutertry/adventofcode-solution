package com.dutertry.adventofcode.year2026;

public class Day8_2 {
    private static final String SEED = "bvkfpthd";
    private static final long PASSWORD_START = 100000000000000L + 1392;
    private static final int PASSWORD_LENGTH = 16;

    public static void main(String[] args) {

        try {
            StringBuilder password = new StringBuilder();
            for(long n = PASSWORD_START; n < PASSWORD_START + PASSWORD_LENGTH; n++) {
                long originN = n;
                while(true) {
                    long step = getStep(originN);
                    if(step == 0) {
                        password.append(SEED.charAt((int)originN-1));
                        break;
                    } else {
                        long last = getLastStepIndex(step);
                        originN = step + last - originN;
                    }
                }
            }
            System.out.println(password);

        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    private static long getStep(long n) {
        if(n <= SEED.length()) {
            return 0;
        }

        double delta = 1-8*(SEED.length()-n);
        double x1 = (-1+Math.sqrt(delta))/2;
        return (long)Math.ceil(x1);
    }

    private static long getLastStepIndex(long step) {
        return SEED.length() + (step*(step+1))/2;
    }
}
