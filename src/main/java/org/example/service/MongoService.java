package org.example.service;

import org.springframework.stereotype.Component;
import java.util.*;
import org.example.model.CuspIdentifierInfo;
import org.example.model.RefDataInfo;

@Component
public class MongoService {
    
    public List<CuspIdentifierInfo> getIdentifierInfoByCusisp(Set<String> cusips) {
        // TODO: Implement get identifier info by cusip
        return new ArrayList<>();
    }
    
    public List<CuspIdentifierInfo> getIdentifierInfoByBondId(Set<String> bondIds) {
        // TODO: Implement get identifier info by bond id
        return new ArrayList<>();
    }
    
    public List<RefDataInfo> getRefDataInfo(Set<String> cusips) {
        // TODO: Implement get ref data info
        return new ArrayList<>();
    }
}
