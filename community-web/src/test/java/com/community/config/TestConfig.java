package com.community.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.messaging.simp.SimpMessagingTemplate;

@TestConfiguration
public class TestConfig {

    @MockBean
    private SimpMessagingTemplate simpMessagingTemplate;
}
