package com.sonora.service.search;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UnifiedSearchService {
    
    private final Map<String, SearchFilter<?>> filterMap = new HashMap<>();

    public UnifiedSearchService() {
        registerFilter(new MusicSearchFilter());
        registerFilter(new AlbumSearchFilter());
        registerFilter(new UserSearchFilter());
        registerFilter(new PlaylistSearchFilter());
    }

    public void registerFilter(SearchFilter<?> filter) {
        filterMap.put(filter.getType(), filter);
    }

    public <T> List<T> search(List<T> items, String query, String type) {
        SearchFilter<T> filter = (SearchFilter<T>) filterMap.get(type);
        
        if (filter == null) {
            return items;
        }
        
        return filter.search(items, query);
    }

    public boolean hasFilter(String type) {
        return filterMap.containsKey(type);
    }

    public java.util.Set<String> getAvailableTypes() {
        return filterMap.keySet();
    }
}
