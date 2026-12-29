package com.example.politimdt;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Holds all MDT data: officer roster, player records and BOLOs.
 * Persisted to config/politimdt.json on server stop, loaded on server start.
 */
public final class MdtState {
    public record Officer(String name, String rank) {
    }

    public record Citation(long time, String officer, String reason) {
    }

    public record Bolo(long id, String text, String officer) {
    }

    public static final Map<String, Officer> OFFICERS = new LinkedHashMap<>();
    public static final Map<String, List<Citation>> RECORDS = new LinkedHashMap<>();
    public static final List<Bolo> BOLOS = new ArrayList<>();
    private static long nextBoloId = 1L;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path SAVE_FILE = net.fabricmc.loader.api.FabricLoader.getInstance()
            .getConfigDir().resolve("politimdt.json");

    private MdtState() {
    }

    public static void init() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> load());
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> save());
    }

    public static long addBolo(String text, String officer) {
        long id = nextBoloId++;
        BOLOS.add(new Bolo(id, text, officer));
        return id;
    }

    public static boolean removeBolo(long id) {
        return BOLOS.removeIf(bolo -> bolo.id() == id);
    }

    public static void addCitation(String playerName, String officer, String reason) {
        RECORDS.computeIfAbsent(playerName.toLowerCase(), key -> new ArrayList<>())
                .add(new Citation(System.currentTimeMillis(), officer, reason));
    }

    public static List<Citation> getRecord(String playerName) {
        return RECORDS.getOrDefault(playerName.toLowerCase(), List.of());
    }

    private static void load() {
        if (!Files.exists(SAVE_FILE)) {
            return;
        }
        try {
            SavedData data = GSON.fromJson(Files.readString(SAVE_FILE), SavedData.class);
            if (data == null) {
                return;
            }
            OFFICERS.clear();
            if (data.officers != null) {
                OFFICERS.putAll(data.officers);
            }
            RECORDS.clear();
            if (data.records != null) {
                RECORDS.putAll(data.records);
            }
            BOLOS.clear();
            if (data.bolos != null) {
                BOLOS.addAll(data.bolos);
            }
            nextBoloId = BOLOS.stream().mapToLong(Bolo::id).max().orElse(0L) + 1L;
        } catch (IOException | RuntimeException e) {
            // Corrupt or unreadable save: start with empty data rather than crashing.
        }
    }

    public static void save() {
        SavedData data = new SavedData();
        data.officers = new LinkedHashMap<>(OFFICERS);
        data.records = new LinkedHashMap<>();
        RECORDS.forEach((key, value) -> data.records.put(key, new ArrayList<>(value)));
        data.bolos = new ArrayList<>(BOLOS);
        try {
            Files.createDirectories(SAVE_FILE.getParent());
            Files.writeString(SAVE_FILE, GSON.toJson(data));
        } catch (IOException e) {
            // Saving is best-effort; the live data stays in memory.
        }
    }

    private static final class SavedData {
        Map<String, Officer> officers;
        Map<String, List<Citation>> records;
        List<Bolo> bolos;
    }
}
