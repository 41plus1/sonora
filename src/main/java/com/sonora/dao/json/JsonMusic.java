package com.sonora.dao.json;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.sonora.dao.Repository;
import com.sonora.model.media.Music;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JsonMusic implements Repository<Music> {
    private static JsonMusic instance;
    private static final String JSON_PATH = "src/main/resources/data/musics.json";
    private List<Music> cache;
    private Gson gson;

    public JsonMusic() {
        this.gson = new Gson();
        this.cache = loadFromFile();
    }

    public static synchronized JsonMusic getInstance() {
        if (instance == null) {
            instance = new JsonMusic();
        }
        return instance;
    }

    private List<Music> loadFromFile() {
        try (Reader reader = new FileReader(JSON_PATH)) {
            Type listType = new TypeToken<ArrayList<Music>>(){}.getType();
            List<Music> list = gson.fromJson(reader, listType);
            return list != null ? list : new ArrayList<>();
        } catch (FileNotFoundException e) {
            return new ArrayList<>();
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private void saveToFile() {
        try (Writer writer = new FileWriter(JSON_PATH)) {
            gson.toJson(cache, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void save(Music music) {
        this.cache.add(music);
        saveToFile();
    }

    @Override
    public void delete(int id) {
        this.cache.removeIf(music -> music.getId() == id);
        saveToFile();
    }

    @Override
    public void update(Music music) {
        for (int i = 0; i < cache.size(); i++) {
            if (cache.get(i).getId() == music.getId()) {
                cache.set(i, music);
                saveToFile();
                return;
            }
        }
    }

    @Override
    public Optional<Music> findById(int id) {
        return cache.stream().filter(music -> music.getId() == id).findFirst();
    }

    @Override
    public List<Music> findAll() {
        return cache;
    }

    @Override
    public List<Integer> findAllIds() {
        return cache.stream().map(Music::getId).toList();
    }
}
