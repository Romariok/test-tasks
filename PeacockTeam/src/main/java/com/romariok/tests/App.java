package com.romariok.tests;

import java.util.*;


public class App {

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("Usage: java -jar PeacockTeam.jar <path-to-input-file>");
            System.exit(1);
        }

        long startTime = System.currentTimeMillis();
        String inputPath = args[0];

        System.out.println("Reading file: " + inputPath);
        List<String[]> rows = FileManager.readFile(inputPath);

        List<List<String[]>> groups = group(rows);

        long elapsed = System.currentTimeMillis() - startTime;

        String outputPath = "output.txt";
        FileManager.writeGroups(groups, outputPath);

        System.out.printf("Finished in %.2f sec. Output: %s%n", elapsed / 1000.0, outputPath);
    }

    public static List<List<String[]>> group(List<String[]> rows) {
        int n = rows.size();
        DSU dsu = new DSU(n);
        Map<Integer, Map<String, Integer>> columnValueIndex = new HashMap<>(); // для каждой колонки храним значения и индексы строк, где эти значения встречались

        for (int i = 0; i < n; i++) {
            String[] row = rows.get(i);
            for (int col = 0; col < row.length; col++) {
                String val = row[col];
                if (val.isEmpty()) continue;

                Integer prev = columnValueIndex
                        .computeIfAbsent(col, k -> new HashMap<>())
                        .putIfAbsent(val, i);

                if (prev != null) {
                    dsu.union(i, prev);
                }
            }
        }

        Map<Integer, List<String[]>> rootToGroup = new LinkedHashMap<>();
        for (int i = 0; i < n; i++) {
            rootToGroup.computeIfAbsent(dsu.find(i), k -> new ArrayList<>()).add(rows.get(i));
        }

        return new ArrayList<>(rootToGroup.values());
    }
}
