package com.sonora.service.search;

import com.sonora.model.collection.Playlist;
import java.util.List;
import java.util.stream.Collectors;

public class PlaylistSearchFilter implements SearchFilter<Playlist> {
    
    @Override
    public List<Playlist> search(List<Playlist> items, String query) {
        String q = query.toLowerCase().trim();
        
        if (q.isEmpty()) {
            return items;
        }
        
        return items.stream()
                .filter(playlist -> 
                    playlist.getName().toLowerCase().contains(q) ||
                    (playlist.getDescription() != null && 
                     playlist.getDescription().toLowerCase().contains(q))
                )
                .collect(Collectors.toList());
    }
    
    @Override
    public String getType() {
        return "playlist";
    }
}
