namespace MyAPI.Configuration
{
    public class OllamaOptions
    {
        public const string SectionName = "Ollama";

        public string BaseUrl { get; set; } = "http://localhost:11434";

        public string Model { get; set; } = "qwen2.5:3b";

        public int TimeoutSeconds { get; set; } = 300;
    }
}