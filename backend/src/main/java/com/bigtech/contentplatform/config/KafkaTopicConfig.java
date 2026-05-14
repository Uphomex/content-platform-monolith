package com.bigtech.contentplatform.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true", matchIfMissing = true)
public class KafkaTopicConfig {

    @Bean
    public NewTopic contentEventsTopic(AppProperties appProperties) {
        return TopicBuilder.name(appProperties.getKafka().getContentTopic())
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic interactionEventsTopic(AppProperties appProperties) {
        return TopicBuilder.name(appProperties.getKafka().getInteractionTopic())
                .partitions(3)
                .replicas(1)
                .build();
    }
}

