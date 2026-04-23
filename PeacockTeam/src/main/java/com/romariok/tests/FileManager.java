package com.romariok.tests;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class FileManager {

    public static List<String[]> readFile(String path) throws IOException {
        Set<String> seen = new HashSet<>();
        List<String[]> rows = new ArrayList<>();

        try (BufferedReader br = Files.newBufferedReader(Path.of(path), StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isEmpty()) continue;

                String[] fields = line.split(";", -1);
                String[] values = new String[fields.length];
                boolean valid = true;

                for (int i = 0; i < fields.length; i++) {
                    String f = fields[i];
                    if (f.isEmpty()) {
                        values[i] = "";
                        continue;
                    }
                    if (f.length() < 2 || f.charAt(0) != '"' || f.charAt(f.length() - 1) != '"') {
                        valid = false;
                        break;
                    }
                    String inner = f.substring(1, f.length() - 1);
                    if (inner.contains("\"")) {
                        valid = false;
                        break;
                    }
                    values[i] = inner;
                }

                if (!valid) continue;

                if (seen.add(line)) {
                    rows.add(values);
                }
            }
        }

        return rows;
    }

    public static void writeGroups(List<List<String[]>> groups, String outPath) throws IOException {
        groups.sort(Comparator.<List<String[]>>comparingInt(List::size).reversed());

        long multiElementGroups = groups.stream().filter(g -> g.size() > 1).count();

        try (BufferedWriter bw = Files.newBufferedWriter(Path.of(outPath), StandardCharsets.UTF_8)) {

            bw.write("Групп с более чем одним элементом: " + multiElementGroups);
            bw.newLine();
            bw.newLine();

            for (int i = 0; i < groups.size(); i++) {
                List<String[]> group = groups.get(i);
                bw.write("Группа " + (i + 1));
                bw.newLine();
                for (String[] row : group) {
                    bw.write(rowToString(row));
                    bw.newLine();
                }
                bw.newLine();
            }
        }
    }

    private static String rowToString(String[] values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) sb.append(';');
            sb.append('"').append(values[i]).append('"');
        }
        return sb.toString();
    }
}
