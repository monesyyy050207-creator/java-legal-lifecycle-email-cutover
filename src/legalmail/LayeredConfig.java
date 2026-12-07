package legalmail;

public record LayeredConfig(String apiKey, String recipient, String senderMode) {
    public static LayeredConfig fromEnvironment() {
        String key = System.getenv("INFRAI_API_KEY");
        String recipient = System.getenv().getOrDefault("DEMO_EMAIL_TO", "lawyer@example.com");
        String senderMode = System.getenv().getOrDefault("MAIL_PROVIDER", "infrai");
        return new LayeredConfig(key, recipient, senderMode);
    }
}
