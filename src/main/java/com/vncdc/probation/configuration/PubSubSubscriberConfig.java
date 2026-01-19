package com.vncdc.probation.configuration;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.cloud.spring.pubsub.core.PubSubTemplate;
import com.google.cloud.spring.pubsub.integration.AckMode;
import com.google.cloud.spring.pubsub.integration.inbound.PubSubInboundChannelAdapter;
import com.google.cloud.spring.pubsub.support.converter.JacksonPubSubMessageConverter;
import com.google.cloud.spring.pubsub.support.converter.PubSubMessageConverter;
import com.vncdc.probation.infras.event.ReservationRequestedEvent;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.channel.ExecutorChannel;
import org.springframework.messaging.MessageChannel;

import java.util.concurrent.Executors;

@Configuration
public class PubSubSubscriberConfig {

    @Bean
    public MessageChannel reservationRequestedChannel() {

        return new ExecutorChannel(Executors.newFixedThreadPool(10));
    }

    @Bean
    public MessageChannel reserveDLQChannel() {
        return new ExecutorChannel(Executors.newFixedThreadPool(10));
    }

    @Bean
    public PubSubInboundChannelAdapter reservationRequestedAdapter(
            PubSubTemplate pubSubTemplate,
            @Qualifier("reservationRequestedChannel") MessageChannel channel
    ) {
        PubSubInboundChannelAdapter adapter =
                new PubSubInboundChannelAdapter(
                        pubSubTemplate,
                        "reservation-request-sub"
                );
        adapter.setOutputChannel(channel);
        adapter.setAckMode(AckMode.MANUAL);

        adapter.setPayloadType(ReservationRequestedEvent.class);

        return adapter;
    }

    @Bean
    public PubSubInboundChannelAdapter reserveDlqAdapter(
            PubSubTemplate pubSubTemplate,
            @Qualifier("reserveDLQChannel") MessageChannel channel
    ) {
        PubSubInboundChannelAdapter adapter =
                new PubSubInboundChannelAdapter(
                        pubSubTemplate,
                        "dlq-sub"
                );
        adapter.setOutputChannel(channel);
        adapter.setAckMode(AckMode.MANUAL);
        adapter.setPayloadType(ReservationRequestedEvent.class);

        return adapter;
    }

    @Bean
    public PubSubMessageConverter pubSubMessageConverter(ObjectMapper objectMapper) {
        return new JacksonPubSubMessageConverter(objectMapper);
    }
}
