package com.bglo.linktracker.config;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.web.client.RestClient;

import nl.basjes.parse.useragent.UserAgent;
import nl.basjes.parse.useragent.UserAgentAnalyzer;

@Configuration
public class TelemetryConfig {

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    public UserAgentAnalyzer userAgentAnalyzer() {
        return UserAgentAnalyzer.newBuilder()
            .withFields(
                UserAgent.AGENT_NAME,
                UserAgent.AGENT_VERSION,
                UserAgent.OPERATING_SYSTEM_NAME,
                UserAgent.OPERATING_SYSTEM_VERSION,
                UserAgent.DEVICE_CLASS,
                UserAgent.AGENT_CLASS
            )
            .withCache(10_000)
            .hideMatcherLoadStats()
            .build();
    }
}
