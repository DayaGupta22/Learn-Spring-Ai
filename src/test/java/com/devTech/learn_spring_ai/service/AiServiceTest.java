package com.devTech.learn_spring_ai.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class AiServiceTest {
    @Autowired
    private AiService aiService;
    @Test
    public void testGetJoke() {
        var joke=aiService.getJoke("technology");
        System.out.println(joke);
    }
}
