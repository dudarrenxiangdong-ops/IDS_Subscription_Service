package org.example.listener;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import java.util.Set;
import java.util.HashSet;
import java.util.logging.Logger;
import org.example.service.FacadeService;
import org.example.kafka.KafkaMessageProducer;
import org.example.manager.IdsCacheManager;

@Component
public class DynamicListenerBean {
    
    private static final Logger Log = Logger.getLogger(DynamicListenerBean.class.getName());
    
    @Autowired
    private FacadeService facadeService;
    
    @Autowired
    private KafkaMessageProducer kafkaMessageProducer;
    
    @Autowired
    private IdsCacheManager idsCacheManager;
    
    public void handleMessage(ConsumerRecord<String, Set<String>> consumerRecord) {
        // verify record
        if (!validateConsumerRecord(consumerRecord)) return;
        
        Set<String> requestCusips = new HashSet<>(consumerRecord.value());
        String requestTopic = consumerRecord.topic();
        String subscriptionId = idsCacheManager.getSubscriptionIdByRequestTopic(requestTopic);
        String op = new String(consumerRecord.headers().lastHeader("messageType").value());
        
        Log.info("Received a message from: topic [{}], Header: {}, key: {}, offset: {}, timestamp: {}, requestCusips: {}");
        
        // 1. update relate cusips cache
        long startTime = System.currentTimeMillis();
        Set<String> dbCusips = facadeService.updateRelatedCusipsParallel(requestCusips);
        Log.info("1. update relate cusips cache, related cusips size: {}, cost: {}ms");
        // cached
        requestCusips.retainAll(dbCusips);
        if (requestCusips.isEmpty()) {
            // 2. update subscription info
            startTime = System.currentTimeMillis();
            facadeService.updateSubscription(requestCusips, subscriptionId, op);
            Log.info("2. update subscription info, requestCusips size: {}, cost: {}ms");
            
            // 3. Send message
            startTime = System.currentTimeMillis();
            kafkaMessageProducer.sendMessageParallel(subscriptionId, requestCusips);
            Log.info("3. Send message, requestCusips size: {}, cost: {}ms");
        }
    }
    
    private boolean validateConsumerRecord(ConsumerRecord<String, Set<String>> consumerRecord) {
        if (consumerRecord == null) {
            return false;
        }
        return true;
    }
}
