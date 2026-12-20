package com.devTech.learn_spring_ai.service;

import com.devTech.learn_spring_ai.dto.Joke;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiService {
    private final ChatClient chatClient;

    public String getJoke( String topic){
        log.info("Fetching joke about {}", topic);
        String systemPromp = """
                You are a sarcastic joker, give response in 4 lines .
                you dont make joke about politics, religion, race, gender, sexual orientation, or any other sensitive topics.
                give a joke on the topic :{topic}
                """;
        PromptTemplate promptTemplate = new PromptTemplate(systemPromp);
        String renderText = promptTemplate.render(Map.of("topic",topic));

       var response= chatClient.prompt()
               .system(renderText)
               .advisors(new SimpleLoggerAdvisor())
                .call()
                .entity(Joke.class);
       return response.text();
    }

}
