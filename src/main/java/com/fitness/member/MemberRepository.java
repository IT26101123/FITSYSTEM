package com.fitness.member;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.StringJoiner;

@Repository
public class MemberRepository {
    private final Path file;

    public MemberRepository(@Value("${app.data-dir}") String dataDir) {
        Path path = Paths.get(dataDir).resolve("members.txt");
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

    private Member fromFields(String[] f) {
        return Member.of(f[0], f[1], f[2], f[3], f[4],
                LocalDate.parse(f[5]), LocalDate.parse(f[6]), LocalDate.parse(f[7]));
    }

    private String toLine(Member m) {
        return join(m.getMemberType(), m.getId(), m.getName(), m.getPhone(), m.getPlanId(),
                m.getJoinDate(), m.getLastRenewalDate(), m.getExpiryDate());
    }

    public synchronized List<Member> findAll() {
        List<Member> items = new ArrayList<>();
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

    public Optional<Member> findById(String id) {
        return findAll().stream().filter(item -> item.getId().equals(id)).findFirst();
    }

    public synchronized void save(Member item) {
        List<Member> all = findAll();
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
        List<Member> all = findAll();
        boolean removed = all.removeIf(item -> item.getId().equals(id));
        if (removed) {
            writeAll(all);
        }
        return removed;
    }

    public synchronized String nextId(String prefix) {
        int max = 0;
        for (Member item : findAll()) {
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

    private void writeAll(List<Member> items) {
        List<String> lines = new ArrayList<>();
        for (Member item : items) {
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
