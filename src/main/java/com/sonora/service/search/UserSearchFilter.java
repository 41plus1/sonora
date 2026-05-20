package com.sonora.service.search;

import com.sonora.model.person.User;
import java.util.List;
import java.util.stream.Collectors;

public class UserSearchFilter implements SearchFilter<User> {
    
    @Override
    public List<User> search(List<User> items, String query) {
        String q = query.toLowerCase().trim();
        
        if (q.isEmpty()) {
            return items;
        }
        
        return items.stream()
                .filter(user -> 
                    user.getUsername().toLowerCase().contains(q)
                )
                .collect(Collectors.toList());
    }
    
    @Override
    public String getType() {
        return "user";
    }
}
