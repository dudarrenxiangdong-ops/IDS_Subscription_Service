package org.example.manager;

import org.springframework.stereotype.Component;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.example.model.IdsRule;

@Component
public class IdsCacheManager {
    
    private Map<String, Object> kafkaTemplateCache = new ConcurrentHashMap<>();
    private Map<String, IdsRule> idsRuleCache = new ConcurrentHashMap<>();
    private Map<String, String> subscriptionIdCache = new ConcurrentHashMap<>();
    private Map<String, IdsRule> requestTopicAndRuleMap = new ConcurrentHashMap<>();
    
    public void cacheKafkaTemplate(String subscriptionId, Object kafkaTemplate) {
        kafkaTemplateCache.put(subscriptionId, kafkaTemplate);
    }
    
    public Object getKafkaTemplateBySubscriptionId(String subscriptionId) {
        return kafkaTemplateCache.get(subscriptionId);
    }
    
    public void cacheIdsRule(String subscriptionId, IdsRule idsRule) {
        idsRuleCache.put(subscriptionId, idsRule);
    }
    
    public IdsRule getIdsRuleBySubscriptionId(String subscriptionId) {
        return idsRuleCache.get(subscriptionId);
    }
    
    public void cacheSubscriptionId(String requestTopic, String subscriptionId) {
        subscriptionIdCache.put(requestTopic, subscriptionId);
    }
    
    public String getSubscriptionIdByRequestTopic(String requestTopic) {
        return subscriptionIdCache.get(requestTopic);
    }
    
    public Map<String, IdsRule> getRequestTopicAndRule() {
        return requestTopicAndRuleMap;
    }
}
