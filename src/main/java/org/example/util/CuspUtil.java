package org.example.util;

import java.util.*;
import java.util.stream.Collectors;
import org.example.model.CuspIdentifierInfo;

public class CuspUtil {
    
    public static Map<String, Set<String>> filterRelatedCusips(Set<String> cusips, Map<String, Set<String>> dbCusipsMap) {
        // TODO: Implement filter related cusips logic
        return new HashMap<>();
    }
    
    public static Map<String, Set<String>> getRelatedCusips(List<CuspIdentifierInfo> allIdentifierInfoList) {
        Map<String, Set<String>> relatedCusipsMap = new HashMap<>();
        
        Map<String, List<CuspIdentifierInfo>> groupByBondId = allIdentifierInfoList.stream()
                .collect(Collectors.groupingBy(CuspIdentifierInfo::getBondId));
        
        groupByBondId.forEach((bondId, infos) -> {
            Set<String> cusips = infos.stream()
                    .map(CuspIdentifierInfo::getCusip)
                    .collect(Collectors.toSet());
            
            for (CuspIdentifierInfo info : infos) {
                relatedCusipsMap.put(info.getCusip(), cusips);
            }
        });
        
        return relatedCusipsMap;
    }
}
