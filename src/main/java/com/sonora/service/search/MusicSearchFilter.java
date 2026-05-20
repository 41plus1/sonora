package com.sonora.service.search;

import com.sonora.model.media.Music;
import java.util.List;
import java.util.stream.Collectors;

public class MusicSearchFilter implements SearchFilter<Music> {
    
    @Override
    public List<Music> search(List<Music> items, String query) {
        String q = query.toLowerCase().trim();
        
        if (q.isEmpty()) {
            return items;
        }
        
        return items.stream()
                .filter(music -> music.getName().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }
    
    @Override
    public String getType() {
        return "music";
    }
}
