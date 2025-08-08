package com.ilogin.storage;

import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.DumperOptions;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class YamlStorage {
    private final Path path;
    private Map<String, Object> root;
    private final Yaml yaml;

    public YamlStorage(Path path) {
        this.path = path;
        DumperOptions opts = new DumperOptions();
        opts.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        this.yaml = new Yaml(opts);
        load();
    }

    @SuppressWarnings("unchecked")
    private void load() {
        try {
            if (Files.exists(path)) {
                try (InputStream in = Files.newInputStream(path)) {
                    root = yaml.loadAs(in, Map.class);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        if (root == null) root = new HashMap<>();
        if (!root.containsKey("players")) root.put("players", new HashMap<String, Object>());
    }

    private void save() {
        try (OutputStream out = Files.newOutputStream(path)) {
            yaml.dump(root, new java.io.OutputStreamWriter(out));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    public boolean isRegistered(UUID uuid) {
        Map<String, Object> players = (Map<String, Object>) root.get("players");
        return players.containsKey(uuid.toString());
    }

    @SuppressWarnings("unchecked")
    public void setPassword(UUID uuid, String hash) {
        Map<String, Object> players = (Map<String, Object>) root.get("players");
        Map<String, Object> info = new HashMap<>();
        info.put("password", hash);
        players.put(uuid.toString(), info);
        save();
    }

    @SuppressWarnings("unchecked")
    public String getPassword(UUID uuid) {
        Map<String, Object> players = (Map<String, Object>) root.get("players");
        if (!players.containsKey(uuid.toString())) return null;
        Map<String, Object> info = (Map<String, Object>) players.get(uuid.toString());
        return (String) info.get("password");
    }
}