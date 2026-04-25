package org.example.kafka;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.logging.Logger;
import org.example.manager.IdsCacheManager;
import org.example.model.RefDataInfo;
import org.example.model.IdsRule;
import org.example.util.CommonConstant;
import org.example.util.CommonUtil;
import org.example.util.CustomThreadPool;

@Component
public class KafkaMessageProducer {
    
    private static final Logger Log = Logger.getLogger(KafkaMessageProducer.class.getName());
    
    @Autowired
    private IdsCacheManager idsCacheManager;
    
    public void sendMessageParallel(String subscriptionId, Set<String> requestCusips) {
        if (CollectionUtils.isEmpty(requestCusips) || StringUtils.isBlank(subscriptionId)) return;
        
        List<Set<String>> splitCusips = CommonUtil.splitSetByThreshold(requestCusips, CommonConstant.IDS_BUILD_THRESHOLD_DATA);
        List<CompletableFuture<Void>> futures = splitCusips.stream()
                .map(cusips -> CompletableFuture.runAsync(
                        () -> sendMessage(subscriptionId, cusips),
                        CustomThreadPool.getExecutor()
                ))
                .collect(Collectors.toList());
        
        CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
        );
        allFutures.join();
    }
    
    private void sendMessage(String subscriptionId, Set<String> cusips) {
        // TODO: Implement send message logic
    }
    
    private boolean verifyRefDataInfo(RefDataInfo refdata) {
        if (refdata == null || refdata.getCusip() == null) {
            return true;  // Invalid data, skip
        }
        return false;  // Valid data
    }
}
