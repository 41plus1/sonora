package com.sonora.service.search;

import com.sonora.model.collection.Album;
import java.util.List;
import java.util.stream.Collectors;

public class AlbumSearchFilter implements SearchFilter<Album> {
    
    @Override
    public List<Album> search(List<Album> items, String query) {
        String q = query.toLowerCase().trim();
        
        if (q.isEmpty()) {
            return items;
        }
        
        return items.stream()
                .filter(album -> 
                    album.getName().toLowerCase().contains(q) ||
                    (album.getDescription() != null && 
                     album.getDescription().toLowerCase().contains(q))
                )
                .collect(Collectors.toList());
    }
    
    @Override
    public String getType() {
        return "album";
    }
}
