# Spring AI Chat Demo

A Spring Boot application that demonstrates AI-powered chat capabilities using Perplexity AI and Mistral AI. The application showcases different AI interaction patterns including direct chat, RAG (Retrieval-Augmented Generation), and group chat simulations.

## Features

- **Perplexity AI Integration**: Direct chat interface with Perplexity's AI models
- **RAG Implementation**: Document-based question answering using vector stores
- **Group Chat Simulation**: Simulate group discussions with AI participants
- **Mistral AI Embeddings**: Utilizes Mistral AI for text embeddings in the RAG pipeline

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- Perplexity AI API key
- Mistral AI API key

## Configuration

Create an `application.properties` file in `src/main/resources/` with the following content:

```properties
spring.application.name=demo

# Perplexity AI Configuration
spring.ai.openai.api-key=your-perplexity-api-key
spring.ai.openai.base-url=https://api.perplexity.ai
spring.ai.openai.chat.completions-path=/chat/completions
spring.ai.openai.chat.options.model=sonar
spring.ai.openai.chat.options.temperature=0.7
spring.ai.openai.embedding.enabled=false

# Mistral AI Configuration
spring.ai.mistralai.api-key=your-mistral-api-key
spring.ai.mistralai.base-url=https://api.mistral.ai
spring.ai.mistralai.embedding.enabled=true

# Vector Store Configuration
app.vectorstore.path=/path/to/vectorstore.json
app.resource=file:/path/to/your/document.pdf
```

## API Endpoints

### Chat Endpoints
- `GET /ai/chat?message=your_message`: Basic chat with Perplexity AI
- `GET /ai/chat/{id}?message=your_message`: Contextual chat with conversation history
- `GET /ai/generate?message=your_prompt`: Generate text based on prompt

### RAG Endpoints
- `GET /ai/chat/rag?question=your_question`: Get AI-generated answers based on document content

### Group Chat Endpoints
- `POST /ai/group/chat/initiate?topic=discussion_topic`: Start a new group discussion

## Running the Application

1. Clone the repository
2. Configure your API keys in `application.properties`
3. Build the project:
   ```bash
   mvn clean install
   ```
4. Run the application:
   ```bash
   mvn spring-boot:run
   ```
5. The application will be available at `http://localhost:8080`

## Project Structure

```
src/main/java/com/example/demo/
├── config/         # Configuration classes
├── controller/     # REST controllers
├── dto/            # Data Transfer Objects
├── service/        # Business logic and AI services
└── DemoApplication.java  # Application entry point
```

## Dependencies

- Spring Boot 3.x
- Spring AI
- Lombok
- Spring Web
- Spring Data

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a new Pull Request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Contact

For any questions or feedback, please open an issue in the repository.