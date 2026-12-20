# Spring AI Provider Connections

A focused guide to connecting a Spring Boot application with different
AI providers using **Spring AI**.

This project covers:

-   Connecting Spring Boot to Ollama and cloud AI providers.
-   Configuring API keys and model names.
-   Understanding Spring AI starters and Spring Boot auto-configuration.
-   Understanding which beans Spring AI creates automatically.
-   Using the common `ChatClient` API to send prompts and receive
    responses.
-   Switching providers without rewriting application business logic.

> Scope: This README focuses on provider connectivity and Spring bean
> auto-configuration. Embeddings, vector databases, and
> Retrieval-Augmented Generation (RAG) are intentionally outside this
> guide.

------------------------------------------------------------------------

## 1. What is Spring AI?

Spring AI is an application framework that provides portable Java
abstractions for communicating with AI models.

Without Spring AI, your application may need to manage each provider's
HTTP API, authentication headers, request format, response format, and
error handling separately.

Spring AI provides a consistent programming model:

``` text
Client / React
      |
      v
Spring Boot REST Controller
      |
      v
Spring AI ChatClient
      |
      v
ChatModel abstraction
      |
      +------ OpenAI
      +------ Ollama
      +------ Google Gemini
      +------ Anthropic Claude
      +------ Mistral AI
      |
      v
AI-generated response
```

The provider-specific implementation is supplied by the Spring AI
starter dependency and its configuration.

**Important:** Spring AI does not run the AI model itself. It connects
your application to a model provider. Ollama is different in deployment
because it can serve a model locally on your computer.

------------------------------------------------------------------------

## 2. Main concepts

  -----------------------------------------------------------------------
  Concept                             Responsibility
  ----------------------------------- -----------------------------------
  AI provider                         Service or runtime that exposes an
                                      AI model, such as OpenAI or Ollama

  Model                               The specific AI model selected from
                                      a provider

  API key                             Credential used to authenticate
                                      with a hosted provider

  Starter dependency                  Adds a provider integration and its
                                      Spring Boot auto-configuration

  `ChatModel`                         Provider-level abstraction used to
                                      communicate with a chat model

  `ChatClient`                        Fluent application API for building
                                      prompts and obtaining model
                                      responses

  `ChatClient.Builder`                Builder Spring AI can
                                      auto-configure and inject

  `Prompt`                            The messages and instructions sent
                                      to the model

  Auto-configuration                  Spring Boot's mechanism for
                                      creating and configuring beans from
                                      classpath dependencies and
                                      properties
  -----------------------------------------------------------------------

### ChatClient vs ChatModel

-   `ChatModel` represents the model integration.
-   `ChatClient` is the convenient API your application code normally
    uses.
-   `ChatClient.Builder` is auto-configured when Spring AI has an
    eligible chat model and the chat-client auto-configuration is
    active.

In a typical application, inject `ChatClient.Builder`, build a
`ChatClient`, and use it in your service.

------------------------------------------------------------------------

## 3. Project requirements

Use compatible Spring Boot and Spring AI versions. Check the official
compatibility table before selecting versions.

Current Spring AI version guidance and dependency management:

-   [Spring AI Project
    Setup](https://docs.spring.io/spring-ai/reference/get-started/project-setup.html)
-   [Spring AI
    Quickstart](https://docs.spring.io/spring-ai/reference/get-started/quickstart.html)

Typical project dependencies:

-   Spring Web
-   One Spring AI model starter
-   Java version supported by your selected Spring Boot release

### Maven dependency management

Import the Spring AI BOM so that Spring AI modules use compatible
versions. The example below uses a version property; set it to a stable
release compatible with your Spring Boot version.

``` xml
<properties>
    <spring-ai.version>YOUR_COMPATIBLE_SPRING_AI_VERSION</spring-ai.version>
</properties>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-bom</artifactId>
            <version>${spring-ai.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

Add `spring-boot-starter-web` and the provider starter you want to use
under `<dependencies>`.

------------------------------------------------------------------------

## 4. Connect to Ollama (local AI)

Ollama runs models locally and exposes an HTTP API. For a normal local
Ollama connection, you do not need a cloud API key.

### Step 1: Install and start Ollama

Download Ollama from:

https://ollama.com/download

Pull a model that your computer can run. For example:

``` bash
ollama pull llama3.2
```

Check the downloaded models:

``` bash
ollama list
```

Ollama normally serves its API at:

``` text
http://localhost:11434
```

Make sure Ollama is running before sending requests from Spring Boot.

### Step 2: Add the Ollama starter

``` xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-ollama</artifactId>
</dependency>
```

### Step 3: Configure `application.properties`

``` properties
spring.application.name=spring-ai-provider-demo

spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.options.model=llama3.2
```

The model name must match a model available in your Ollama installation.

### Step 4: Understand the connection

``` text
Spring Boot
    |
    | ChatClient request
    v
Spring AI Ollama integration
    |
    | HTTP request to localhost:11434
    v
Ollama server
    |
    v
Local model (llama3.2)
    |
    v
Generated response
```

Useful documentation:

https://docs.spring.io/spring-ai/reference/api/chat/ollama-chat.html

------------------------------------------------------------------------

## 5. Connect to OpenAI (cloud AI)

OpenAI provides hosted models through an API. You need an OpenAI API key
and an available API account with billing or credits configured as
required.

### Step 1: Create an API key

Create a key from the OpenAI platform:

https://platform.openai.com/api-keys

Never commit an API key to GitHub or put it directly in Java source
code.

### Step 2: Add the OpenAI starter

``` xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

### Step 3: Set the API key as an environment variable

PowerShell (current terminal session):

``` powershell
$env:OPENAI_API_KEY="your-api-key"
```

For a persistent Windows environment variable, use Windows Environment
Variables settings, then restart the terminal or IDE.

### Step 4: Configure `application.properties`

``` properties
spring.ai.openai.api-key=${OPENAI_API_KEY}
spring.ai.openai.chat.options.model=gpt-4o-mini
```

Choose a model that is currently available to your API account.

### Step 5: Understand the connection

``` text
Spring Boot
    |
    v
Spring AI OpenAI integration
    |
    | HTTPS request + API authentication
    v
OpenAI API
    |
    v
Selected OpenAI model
    |
    v
Generated response
```

Useful documentation:

https://docs.spring.io/spring-ai/reference/api/chat/openai-chat.html

------------------------------------------------------------------------

## 6. Other AI providers

Spring AI provides integrations for several hosted and local providers.
Most hosted providers require credentials. Exact property names, model
names, and supported capabilities are provider-specific.

  ---------------------------------------------------------------------------------------------------
  Provider                Maven starter                            Typical credential/configuration
  ----------------------- ---------------------------------------- ----------------------------------
  OpenAI                  `spring-ai-starter-model-openai`         `spring.ai.openai.api-key`

  Ollama                  `spring-ai-starter-model-ollama`         Local Ollama URL and model;
                                                                   normally no API key

  Anthropic               `spring-ai-starter-model-anthropic`      `spring.ai.anthropic.api-key`

  Google GenAI            `spring-ai-starter-model-google-genai`   `spring.ai.google.genai.api-key`

  Mistral AI              `spring-ai-starter-model-mistral-ai`     `spring.ai.mistralai.api-key`

  DeepSeek                `spring-ai-starter-model-deepseek`       `spring.ai.deepseek.api-key`

  Amazon Bedrock          Provider-specific Bedrock starter        AWS credentials and region
                                                                   configuration
  ---------------------------------------------------------------------------------------------------

The starter artifact and property names can evolve between Spring AI
releases. Always confirm them in the provider's current official
documentation before adding a dependency.

Provider documentation:

-   [Choosing a Model
    Provider](https://docs.spring.io/spring-ai/reference/get-started/choose-provider.html)
-   [Model Provider
    Integrations](https://docs.spring.io/spring-ai/reference/integrations/models/index.html)
-   [Anthropic
    Chat](https://docs.spring.io/spring-ai/reference/api/chat/anthropic-chat.html)
-   [Google GenAI
    Chat](https://docs.spring.io/spring-ai/reference/api/chat/google-genai-chat.html)
-   [Mistral AI
    Chat](https://docs.spring.io/spring-ai/reference/api/chat/mistralai-chat.html)
-   [DeepSeek
    Chat](https://docs.spring.io/spring-ai/reference/api/chat/deepseek-chat.html)

------------------------------------------------------------------------

## 7. How Spring AI automatically creates beans

This is one of the most important Spring AI concepts.

Normally, in Spring Boot, you create objects and register them as Spring
beans using annotations such as `@Component`, `@Service`, or `@Bean`.

With Spring AI provider starters, much of the provider configuration is
created automatically.

### What happens when you add a starter?

For example, when you add:

``` xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

Spring Boot can discover the provider's auto-configuration classes
through the starter's dependencies.

At application startup, auto-configuration uses:

1.  Classes available on the classpath.
2.  Configuration properties from `application.properties` or
    `application.yml`.
3.  Conditional configuration rules.
4.  Existing beans in the application context.

For an OpenAI setup, the auto-configuration can create and configure the
provider-specific infrastructure, including an OpenAI `ChatModel` bean.
Spring AI's chat-client auto-configuration can then provide a
`ChatClient.Builder`.

Conceptually:

``` text
Add OpenAI starter
       |
       v
Spring Boot starts
       |
       v
Auto-configuration is discovered
       |
       v
Read spring.ai.openai.* properties
       |
       v
Configure OpenAI connection and ChatModel
       |
       v
Configure ChatClient.Builder
       |
       v
Spring application context
       |
       v
Inject ChatClient.Builder into your class
```

You generally do not need to manually create the provider's `ChatModel`
or `ChatClient.Builder` for a standard single-provider setup.

### Inject the automatically configured builder

``` java
@Service
public class AIService {

    private final ChatClient chatClient;

    public AIService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String generateResponse(String prompt) {

        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }
}
```

What is happening?

-   Spring creates the `AIService` bean.
-   Spring injects the auto-configured `ChatClient.Builder`.
-   Your constructor builds a `ChatClient`.
-   `prompt()` starts a prompt request.
-   `user(prompt)` adds the user's message.
-   `call()` performs the model call.
-   `content()` extracts the generated text.

The same service code can work with Ollama or OpenAI when the
application is configured with the corresponding provider and a single
eligible chat model.

**Remember:** Auto-configuration does not mean Spring AI automatically
chooses every AI service on the internet. You add the integration you
want, provide the required configuration, and Spring Boot creates the
applicable beans.

------------------------------------------------------------------------

## 8. Build a REST API for AI prompts

A simple layered structure:

``` text
src/main/java/com/example/springai
    |
    +-- controller
    |      +-- AIController.java
    |
    +-- service
    |      +-- AIService.java
    |
    +-- SpringAiApplication.java
```

### AIService.java

``` java
package com.example.springai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AIService {

    private final ChatClient chatClient;

    public AIService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String askAI(String prompt) {

        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }
}
```

### AIController.java

``` java
package com.example.springai.controller;

import com.example.springai.service.AIService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    private final AIService aiService;

    public AIController(AIService aiService) {
        this.aiService = aiService;
    }

    @GetMapping("/ask")
    public String ask(@RequestParam String prompt) {
        return aiService.askAI(prompt);
    }
}
```

### Test the endpoint

Start your Spring Boot application and call:

``` http
GET http://localhost:8080/api/ai/ask?prompt=Explain%20Spring%20Boot
```

The request flow is:

``` text
Client
  |
  v
AIController
  |
  v
AIService
  |
  v
ChatClient
  |
  v
Configured ChatModel
  |
  v
AI Provider
  |
  v
Response returned to client
```

------------------------------------------------------------------------

## 9. Can one application connect to multiple AI providers?

Yes. Spring AI supports applications that use multiple models.

However, there is an important distinction:

-   **Switching providers:** Use one provider's starter and
    configuration at a time. The common `ChatClient` code can remain
    unchanged.
-   **Using multiple providers simultaneously:** Add the required
    starters and configure the model selection and individual model
    beans carefully.

### Why does this matter?

If two provider starters both try to configure a chat model, the
application may have more than one `ChatModel` bean.

The auto-configured `ChatClient.Builder` needs an unambiguous model
selection. Do not assume Spring will automatically know which provider
you intend to call.

For multiple chat providers, explicitly inject the provider-specific
`ChatModel` beans and create separate clients.

Conceptual example:

``` java
@Configuration
public class AIClientConfig {

    @Bean
    public ChatClient openAIChatClient(
            @Qualifier("openAiChatModel") ChatModel chatModel) {

        return ChatClient.builder(chatModel).build();
    }

    @Bean
    public ChatClient ollamaChatClient(
            @Qualifier("ollamaChatModel") ChatModel chatModel) {

        return ChatClient.builder(chatModel).build();
    }
}
```

> Bean names and qualifiers depend on the actual auto-configured bean
> names in your Spring AI version. Inspect the application context or
> provider auto-configuration before using these qualifiers. The example
> illustrates the design, not a universal copy-paste configuration.

You can then inject the appropriate `ChatClient` into your service using
`@Qualifier`.

For detailed guidance:

https://docs.spring.io/spring-ai/reference/api/chatclient.html

------------------------------------------------------------------------

## 10. API key management and security

Do not write API keys directly in your source code or commit them to
Git.

Avoid:

``` properties
spring.ai.openai.api-key=sk-your-real-secret-key
```

Prefer:

``` properties
spring.ai.openai.api-key=${OPENAI_API_KEY}
```

Set the environment variable outside your source code.

Security checklist:

-   Keep API keys outside Git repositories.
-   Add local secret files to `.gitignore`.
-   Use environment variables or a secret manager.
-   Never return API keys from REST endpoints.
-   Do not log authorization headers or secrets.
-   Rotate a key immediately if it is exposed.
-   Apply authentication, rate limits, and usage limits to public AI
    endpoints.

------------------------------------------------------------------------

## 11. Common connection problems

  -----------------------------------------------------------------------
  Problem                             Things to check
  ----------------------------------- -----------------------------------
  API key error                       Check the environment variable and
                                      property name

  401 Unauthorized                    Check whether the API key is valid

  429 Too Many Requests               Check provider rate limits and
                                      account quota

  Model not found                     Check the configured model name and
                                      account access

  Ollama connection refused           Confirm Ollama is running and the
                                      URL is correct

  Ollama model not found              Run `ollama list` and pull the
                                      required model

  `ChatClient.Builder` missing        Check the starter, Spring AI
                                      version compatibility, and
                                      auto-configuration

  Multiple `ChatModel` beans          Configure model selection or inject
                                      the required model explicitly

  Dependency resolution error         Check BOM version, artifact name,
                                      repositories, and Spring Boot
                                      compatibility
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 12. What I should understand after this module

After completing this provider-connection module, I should be able to
explain:

-   What Spring AI is and why it is useful.
-   How Spring Boot connects to Ollama.
-   How Spring Boot connects to OpenAI using an API key.
-   How other AI provider starters work.
-   What a Spring AI starter dependency provides.
-   How Spring Boot auto-configuration works.
-   How `ChatModel`, `ChatClient`, and `ChatClient.Builder` differ.
-   How Spring injects the automatically configured builder.
-   How a prompt travels from REST controller to an AI provider and
    back.
-   How to switch providers.
-   Why multiple providers can require explicit bean selection.
-   How to keep API keys secure.

------------------------------------------------------------------------

## 13. Official learning resources

1.  [Spring AI
    Documentation](https://docs.spring.io/spring-ai/reference/)
2.  [Spring AI
    Quickstart](https://docs.spring.io/spring-ai/reference/get-started/quickstart.html)
3.  [Spring AI Project Setup and
    BOM](https://docs.spring.io/spring-ai/reference/get-started/project-setup.html)
4.  [Choosing a Model
    Provider](https://docs.spring.io/spring-ai/reference/get-started/choose-provider.html)
5.  [OpenAI Chat
    Integration](https://docs.spring.io/spring-ai/reference/api/chat/openai-chat.html)
6.  [Ollama Chat
    Integration](https://docs.spring.io/spring-ai/reference/api/chat/ollama-chat.html)
7.  [ChatClient
    API](https://docs.spring.io/spring-ai/reference/api/chatclient.html)

------------------------------------------------------------------------

## Final understanding

The central idea is:

**Spring AI provides a common Java interface, provider starters supply
the integrations, and Spring Boot auto-configuration creates the
required infrastructure beans from the dependencies and configuration.**

Your application can focus on business logic and prompt handling instead
of manually implementing every provider's HTTP integration.

The next learning stage can build on this foundation with prompt
engineering, structured output, streaming, conversation memory, and tool
calling.
