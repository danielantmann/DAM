package com.example.gestortareas.data;

import com.example.gestortareas.model.Tarea;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TareaRepository {
    private static final Path FILE = Path.of(System.getProperty("user.home"), "gestor_tareas.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static TareaRepository instance;

    private List<Tarea> tareas = new ArrayList<>();

    private TareaRepository() {
        load();
    }

    public static TareaRepository getInstance() {
        if (instance == null) instance = new TareaRepository();
        return instance;
    }

    public List<Tarea> findAll() {
        return new ArrayList<>(tareas);
    }

    public void add(Tarea t) {
        if (t.getId() == null || t.getId().isBlank()) {
            t.setId(UUID.randomUUID().toString());
        }
        tareas.add(t);
        save();
    }

    public void update(Tarea t) {
        for (int i = 0; i < tareas.size(); i++) {
            if (tareas.get(i).getId().equals(t.getId())) {
                tareas.set(i, t);
                save();
                return;
            }
        }
    }

    public void delete(Tarea t) {
        tareas.removeIf(x -> x.getId().equals(t.getId()));
        save();
    }

    private void load() {
        if (!Files.exists(FILE)) return;
        try (Reader r = Files.newBufferedReader(FILE)) {
            Type type = new TypeToken<List<Tarea>>() {}.getType();
            List<Tarea> loaded = GSON.fromJson(r, type);
            if (loaded != null) tareas = loaded;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) {
            GSON.toJson(tareas, w);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}