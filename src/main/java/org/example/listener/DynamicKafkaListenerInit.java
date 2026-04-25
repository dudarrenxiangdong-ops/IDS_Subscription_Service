package org.example.listener;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.config.MethodKafkaListenerEndpoint;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.handler.annotation.support.DefaultMessageHandlerMethodFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.logging.Logger;
import org.springframework.kafka.core.ConsumerFactory;
import java.lang.reflect.Method;
import org.example.model.IdsRule;
import org.example.manager.IdsCacheManager;
import org.example.event.DynamicListenersFinishedEvent;

@Component
public class DynamicKafkaListenerInit implements CommandLineRunner {
    
    private static final Logger Log = Logger.getLogger(DynamicKafkaListenerInit.class.getName());
    
    @Autowired
    private MongoTemplate mongoTemplate;
    
    @Autowired
    private KafkaListenerEndpointRegistry registry;

    @Autowired
    private ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerContainerFactory;

    @Autowired
    private ConsumerFactory<String, Object> consumerFactory;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;
    
    @Autowired
    private IdsCacheManager idsCacheManager;
    
    @Autowired
    private DynamicListenerBean dynamicListenerBean;
    
    @Autowired
    private ApplicationEventPublisher eventPublisher;
    
    @Override
    public void run(String... args) {
        // Load all Rules
        List<IdsRule> rules = mongoTemplate.findAll(IdsRule.class);
        for (IdsRule rule : rules) {
            // Skip rules that fail verification
            if (!validateRule(rule)) continue;
            
            String subscriptionId = rule.getSubscriptionId();
            try {
                // cache subscriptionId <-> kafkaTemplates
                idsCacheManager.cacheKafkaTemplate(subscriptionId, createKafkaTemplate(rule));
                // cache subscriptionId <-> idsRule
                idsCacheManager.cacheIdsRule(subscriptionId, rule);
                // cache requestTopic <-> subscriptionId
                idsCacheManager.cacheSubscriptionId(rule.getKafkaConfig().getRequestTopic(), subscriptionId);
                // cache requestTopic <-> rule
                idsCacheManager.getRequestTopicAndRule().put(rule.getKafkaConfig().getRequestTopic(), rule);
                
                Log.info("Begin registering kafka listener: " + subscriptionId);
                // register dynamic kafkaListener
                registerDynamicListener(rule);
                Log.info("Kafka listener {} registration completed." + subscriptionId);
            } catch (Exception e) {
                Log.severe("Register failed: subscriptionId [" + subscriptionId + "]");
            }
        }
        // Publish dynamic listener finished event
        eventPublisher.publishEvent(new DynamicListenersFinishedEvent(this));
    }
    
    private boolean validateRule(IdsRule rule) {
        // Validate rule implementation
        return rule != null
                && rule.getSubscriptionId() != null
                && rule.getKafkaConfig() != null
                && rule.getKafkaConfig().getRequestTopic() != null;
    }
    
    private KafkaTemplate<String, Object> createKafkaTemplate(IdsRule rule) {
        return kafkaTemplate;
    }
    
    private void registerDynamicListener(IdsRule rule) throws Exception {
        // create consumerFactory
        createConsumerFactory(rule);
        
        // create Kafka listener for request topic
        MethodKafkaListenerEndpoint<String, Object> endpoint = createMethodKafkaListenerEndpoint(rule);
        // registry kafka listener
        registry.registerListenerContainer(endpoint, kafkaListenerContainerFactory, true);
    }
    
    private ConsumerFactory<String, Object> createConsumerFactory(IdsRule rule) {
        return consumerFactory;
    }
    
    private MethodKafkaListenerEndpoint<String, Object> createMethodKafkaListenerEndpoint(IdsRule rule) {
        String requestTopic = rule.getKafkaConfig().getRequestTopic();
        // Create Endpoint
        MethodKafkaListenerEndpoint<String, Object> endpoint = new MethodKafkaListenerEndpoint<>();
        endpoint.setId("dynamic-listener-" + requestTopic);
        
        // set groupId, priority: subscriptionGroup > clientId > requestTopic
        String groupId = requestTopic;
        if (rule.getKafkaConfig().getClientId() != null && !rule.getKafkaConfig().getClientId().isEmpty()) {
            groupId = rule.getKafkaConfig().getClientId();
        }
        if (rule.getSubscriptionGroup() != null && !rule.getSubscriptionGroup().isEmpty()) {
            groupId = rule.getSubscriptionGroup();
        }
        endpoint.setGroupId("dynamic-group-" + groupId);
        
        endpoint.setTopics(requestTopic);
        endpoint.setBean(dynamicListenerBean);
        try {
            // callback function
            Method handleMessageMethod = dynamicListenerBean.getClass().getMethod("handleMessage", org.apache.kafka.clients.consumer.ConsumerRecord.class);
            endpoint.setMethod(handleMessageMethod);
            endpoint.setMessageHandlerMethodFactory(new DefaultMessageHandlerMethodFactory());
        } catch (NoSuchMethodException e) {
            Log.severe("Set kafkaListener callback method failed: subscriptionId [" + rule.getSubscriptionId() + "]");
        }
        return endpoint;
    }
}
