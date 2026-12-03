package com.example.vis_reservation.data.identitymap;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class IdentityMap {

    private final Map<Key, Object> map = new HashMap<>();

    private record Key(Class<?> type, long id) {}

    public <T> void put(Class<T> type, long id, T value) {
        map.put(new Key(type, id), value);
    }

    // vrati vec z mapy, kdyz tam neni, nacte ji a ulozi
    public <T> T get(Class<T> type, long id, Supplier<T> loader) {
        T value =  (T) map.get(new Key(type, id));
        if (value == null) {
            value = loader.get();
            if (value != null) {
                put(type, id, value);
            }
        }
        return value;
    }


}
