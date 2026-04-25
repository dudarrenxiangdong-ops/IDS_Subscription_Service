package org.example.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.logging.Logger;
import org.example.model.IdsRule;
import org.example.model.CuspIdentifierInfo;
import org.example.util.CuspUtil;
import org.example.util.CommonConstant;
import org.example.util.CommonUtil;
import org.example.util.CustomThreadPool;

@Service
public class FacadeService {
    
    private static final Logger Log = Logger.getLogger(FacadeService.class.getName());
    
    @Autowired
    private MongoService mongoService;
    
    @Autowired
    private RedisService redisService;
    
    /**
     * Update related cusips in parallel
     */
    public Set<String> updateRelatedCusipsParallel(Set<String> requestCusips) {
        List<Set<String>> splitCusips = CommonUtil.splitSetByThreshold(requestCusips, CommonConstant.IDS_BUILD_THRESHOLD_DATA);
        List<CompletableFuture<Set<String>>> futures = splitCusips.stream()
                .map(cusips -> CompletableFuture.supplyAsync(
                        () -> updateRelatedCusips(cusips),
                        CustomThreadPool.getExecutor()
                ))
                .collect(Collectors.toList());
        
        CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
        );
        allFutures.join();
        
        return futures.stream()
                .flatMap(future -> future.getNow(Collections.emptySet()).stream())
                .collect(Collectors.toSet());
    }
    
    public Set<String> updateRelatedCusips(Set<String> cusips) {
        // obtain cusips from mongodb
        Map<String, Set<String>> dbCusipsMap = getRelatedCusips(cusips);
        
        // filter related cusip
        Map<String, Set<String>> relatedCusipsMap = CuspUtil.filterRelatedCusips(cusips, dbCusipsMap);
        
        // add related cusips
        redisService.addRelatedCusips(relatedCusipsMap);
        
        return new HashSet<>(dbCusipsMap.keySet());
    }
    
    public Map<String, Set<String>> getRelatedCusips(Set<String> cusips) {
        if (CollectionUtils.isEmpty(cusips)) return new HashMap<>();
        
        List<CuspIdentifierInfo> identifierInfoList = mongoService.getIdentifierInfoByCusisp(cusips);
        if (CollectionUtils.isEmpty(identifierInfoList)) return new HashMap<>();
        
        Set<String> bondIds = identifierInfoList.stream()
                .map(CuspIdentifierInfo::getBondId)
                .collect(Collectors.toSet());
        List<CuspIdentifierInfo> allIdentifierInfoList = mongoService.getIdentifierInfoByBondId(bondIds);
        
        return CuspUtil.getRelatedCusips(allIdentifierInfoList);
    }
    
    public void updateSubscription(Set<String> cusips, String subscriptionId) {
        if (CollectionUtils.isEmpty(cusips) || StringUtils.isEmpty(subscriptionId)) {
            return;
        }
        
        // Get all cusips currently subscribed
        Set<String> currentCusips = redisService.getSubscriptionCusips(subscriptionId);
        if (CollectionUtils.isEmpty(currentCusips)) {
            redisService.addSubscription(cusips, subscriptionId);
        } else {
            // 1. remove cusips that are no longer subscribed
            Set<String> toRemoveCusips = new HashSet<>(currentCusips);
            toRemoveCusips.removeAll(cusips);
            redisService.removeSubscription(toRemoveCusips, subscriptionId);
            
            // 2. Add new subscription
            Set<String> toAddCusips = new HashSet<>(cusips);
            toAddCusips.removeAll(currentCusips);
            redisService.addSubscription(toAddCusips, subscriptionId);
        }
    }
    
    public void updateSubscription(Set<String> cusips, String subscriptionId, String op) {
        if (CollectionUtils.isEmpty(cusips) || StringUtils.isEmpty(subscriptionId) || StringUtils.isEmpty(op)) {
            return;
        }
        
        // add cusip
        if (CommonConstant.KAFKA_MESSAGE_ADD.equalsIgnoreCase(op)) {
            redisService.addSubscription(cusips, subscriptionId);
        }
        // init cusip
        else if (CommonConstant.KAFKA_MESSAGE_INIT.equalsIgnoreCase(op)) {
            updateSubscription(cusips, subscriptionId);
        }
    }
}
