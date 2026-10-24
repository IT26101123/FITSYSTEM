package com.fitness.schedule;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.StringJoiner;

@Repository
public class ClassRepository {
    private final Path file;

    public ClassRepository(@Value("${app.data-dir}") String dataDir) {
        Path path = Paths.get(dataDir).resolve("classes.txt");
        try {
            Files.createDirectories(path.getParent());
            if (Files.notExists(path)) {
                Files.createFile(path);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot prepare data file " + path, e);
        }
        this.file = path;
    }

    private FitnessClass fromFields(String[] f) {
        return FitnessClass.of(f[0], f[1], f[2], f[3], f[4], f[5], Integer.parseInt(f[6]), Integer.parseInt(f[7]));
    }

    private String toLine(FitnessClass c) {
        return join(c.getClassType(), c.getId(), c.getName(), c.getTrainerId(), c.getDay(),
                c.getStartTime(), c.getDurationMinutes(), c.getCapacity());
    }

    public synchronized List<FitnessClass> findAll() {
        List<FitnessClass> items = new ArrayList<>();
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (line.isBlank()) {
                    continue;
                }
                try {
                    items.add(fromFields(line.split("\\|", -1)));
                } catch (RuntimeException ignored) {
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + file, e);
        }
        return items;
    }

    public Optional<FitnessClass> findById(String id) {
        return findAll().stream().filter(item -> item.getId().equals(id)).findFirst();
    }

    public synchronized void save(FitnessClass item) {
        List<FitnessClass> all = findAll();
        boolean replaced = false;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId().equals(item.getId())) {
                all.set(i, item);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            all.add(item);
        }
        writeAll(all);
    }

    public synchronized boolean deleteById(String id) {
        List<FitnessClass> all = findAll();
        boolean removed = all.removeIf(item -> item.getId().equals(id));
        if (removed) {
            writeAll(all);
        }
        return removed;
    }

    public synchronized String nextId(String prefix) {
        int max = 0;
        for (FitnessClass item : findAll()) {
            String id = item.getId();
            if (id.startsWith(prefix)) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(prefix.length())));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return prefix + String.format("%03d", max + 1);
    }

    private void writeAll(List<FitnessClass> items) {
        List<String> lines = new ArrayList<>();
        for (FitnessClass item : items) {
            lines.add(toLine(item));
        }
        try {
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write " + file, e);
        }
    }

    private static String join(Object... fields) {
        StringJoiner joiner = new StringJoiner("|");
        for (Object field : fields) {
            String text = field == null ? "" : String.valueOf(field);
            joiner.add(text.replace("|", " ").replace("\r", " ").replace("\n", " ").trim());
        }
        return joiner.toString();
    }
}
