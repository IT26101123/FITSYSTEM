package com.fitness.auth;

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
public class AdminRepository {
    private final Path file;

    public AdminRepository(@Value("${app.data-dir}") String dataDir) {
        Path path = Paths.get(dataDir).resolve("admins.txt");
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

    private Admin fromFields(String[] f) {
        return new Admin(f[0], f[1], f[2], f[3]);
    }

    private String toLine(Admin a) {
        return join(a.getId(), a.getName(), a.getUsername(), a.getPasswordHash());
    }

    public Optional<Admin> findByUsername(String username) {
        return findAll().stream().filter(a -> a.getUsername().equalsIgnoreCase(username)).findFirst();
    }

    public synchronized List<Admin> findAll() {
        List<Admin> items = new ArrayList<>();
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

    public synchronized void save(Admin item) {
        List<Admin> all = findAll();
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

    private void writeAll(List<Admin> items) {
        List<String> lines = new ArrayList<>();
        for (Admin item : items) {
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
