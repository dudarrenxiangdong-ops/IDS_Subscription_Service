package org.example.util;

import java.util.*;

public class CommonUtil {
    
    public static <T> List<Set<T>> splitSetByThreshold(Set<T> set, int threshold) {
        List<Set<T>> result = new ArrayList<>();
        if (set == null || set.isEmpty()) {
            return result;
        }
        
        List<T> list = new ArrayList<>(set);
        for (int i = 0; i < list.size(); i += threshold) {
            int end = Math.min(i + threshold, list.size());
            result.add(new HashSet<>(list.subList(i, end)));
        }
        
        return result;
    }
}
