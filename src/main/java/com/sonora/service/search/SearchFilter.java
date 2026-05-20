package com.sonora.service.search;

import java.util.List;

public interface SearchFilter<T> {
    List<T> search(List<T> items, String query);
    String getType();
}
