package com.example.dining_manage;

import com.example.Config.AiPrompt;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class AiPromptTest {

    @Autowired
    private AiPrompt aiPrompt;

    @Test
    void shouldLoadPromptFromYaml() {
        System.out.println(aiPrompt.getPrompt());
    }
}