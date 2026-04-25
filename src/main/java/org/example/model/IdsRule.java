package org.example.model;

import java.util.*;

public class IdsRule {
    
    private String subscriptionId;
    private KafkaConfig kafkaConfig;
    private String subscriptionGroup;
    private Criteria criteria;
    
    public String getSubscriptionId() {
        return subscriptionId;
    }
    
    public void setSubscriptionId(String subscriptionId) {
        this.subscriptionId = subscriptionId;
    }
    
    public KafkaConfig getKafkaConfig() {
        return kafkaConfig;
    }
    
    public void setKafkaConfig(KafkaConfig kafkaConfig) {
        this.kafkaConfig = kafkaConfig;
    }
    
    public String getSubscriptionGroup() {
        return subscriptionGroup;
    }
    
    public void setSubscriptionGroup(String subscriptionGroup) {
        this.subscriptionGroup = subscriptionGroup;
    }
    
    public Criteria getCriteria() {
        return criteria;
    }
    
    public void setCriteria(Criteria criteria) {
        this.criteria = criteria;
    }
    
    public static class KafkaConfig {
        private String requestTopic;
        private String targetTopic;
        private String clientId;
        
        public String getRequestTopic() {
            return requestTopic;
        }
        
        public void setRequestTopic(String requestTopic) {
            this.requestTopic = requestTopic;
        }
        
        public String getTargetTopic() {
            return targetTopic;
        }
        
        public void setTargetTopic(String targetTopic) {
            this.targetTopic = targetTopic;
        }
        
        public String getClientId() {
            return clientId;
        }
        
        public void setClientId(String clientId) {
            this.clientId = clientId;
        }
    }
    
    public static class Criteria {
        private List<String> columns;
        
        public List<String> getColumns() {
            return columns;
        }
        
        public void setColumns(List<String> columns) {
            this.columns = columns;
        }
    }
}
