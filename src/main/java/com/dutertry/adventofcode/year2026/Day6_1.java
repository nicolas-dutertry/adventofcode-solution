package com.dutertry.adventofcode.year2026;

import com.dutertry.adventofcode.AdventObjectMap;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Day6_1 {
    public static void main(String[] args) {

        try {
            List<String> lines = AdventUtils.getLines(6);
            Map<String, Set<String>> connectionMap = new HashMap<>();
            for(String line : lines) {
                String[] parts = StringUtils.split(line, "-");
                String id = parts[0];
                String other = parts[1];
                parts = StringUtils.split(other, ",");
                Set<String> connections = new HashSet<>(Arrays.asList(parts));
                connectionMap.compute(id, (k, v) -> {
                    if( v == null) {
                        v = new HashSet<>();
                    }
                    v.addAll(connections);
                    return v;
                });
                for(String connection: connections) {
                    connectionMap.compute(connection, (k, v) -> {
                        if( v == null) {
                            v = new HashSet<>();
                        }
                        v.add(id);
                        return v;
                    });
                }
            }

            String topleft = null;
            for(Map.Entry<String, Set<String>> entry : connectionMap.entrySet()) {
                if(entry.getValue().size() == 2) {
                    topleft = entry.getKey();
                    break;
                }
            }

            int size = (int)Math.sqrt(connectionMap.size());

            AdventObjectMap<String> map = new AdventObjectMap<>(size, size, "");
            Set<String> inMap = new HashSet<>();
            map.setObject(0, 0, topleft);
            inMap.add(topleft);

            for(int x = 1; x < size; x++) {
                String prevId = map.getObject(x-1, 0);
                Set<String> connections = connectionMap.get(prevId);
                String id = null;
                for(String connection : connections) {
                    if(!inMap.contains(connection) && connectionMap.get(connection).size() < 4) {
                        id = connection;
                        break;
                   }
                }
                map.setObject(x, 0, id);
                inMap.add(id);
            }

            for(int y = 1; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    String topId = map.getObject(x, y - 1);
                    String id = getRemaining(connectionMap.get(topId), inMap);
                    map.setObject(x, y, id);
                    inMap.add(id);
                }
            }
            System.out.println(map.getObject(20, 20));
            map.print(System.out);

        } catch(IOException e) {
            e.printStackTrace();
        }
    }

    private static String getRemaining(Set<String> connections, Set<String> inMap) {
        for(String connection : connections) {
            if(!inMap.contains(connection)) {
                return connection;
            }
        }
        return null;
    }
}
