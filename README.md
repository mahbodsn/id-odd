# id-odd

Why check if a number is odd simply, when you can ask an AI instead.

`id-odd` asks a large language model whether a number is odd, instead of computing `n % 2 != 0`. It's backed by [Groq](https://console.groq.com)'s free-tier, OpenAI-compatible chat completions API.

## Install

```xml
<dependency>
  <groupId>io.github.mahbodsn</groupId>
  <artifactId>id-odd</artifactId>
  <version>1.0.0</version>
</dependency>
```

## Usage

```java
IsOddAi isOddAi = new IsOddAi(System.getenv("GROQ_API_KEY"));
boolean odd = isOddAi.isOdd(42); // false, according to AI
```

Get a free API key at [console.groq.com](https://console.groq.com) — no billing information required.

By default it uses the `llama-3.1-8b-instant` model. To use a different model or an OpenAI-compatible endpoint:

```java
new IsOddAi(apiKey, "llama-3.3-70b-versatile");
new IsOddAi(apiKey, "llama-3.3-70b-versatile", "https://api.groq.com/openai/v1/chat/completions");
```

## Notes

- `isOdd` throws `IOException` on request/HTTP failures and `IllegalStateException` if the AI's answer can't be parsed as true/false.
- Never hardcode your API key — load it from an environment variable or secrets manager, same as any other credential.

## License

MIT
