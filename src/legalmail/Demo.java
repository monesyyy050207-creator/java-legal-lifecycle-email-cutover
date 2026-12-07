package legalmail;

public final class Demo {
    public static void main(String[] args) throws Exception {
        LayeredConfig config = LayeredConfig.fromEnvironment();
        LifecycleEvent event = LifecycleEvent.signedDocument(config.recipient(), config.recipient(), "engagement.pdf");
        LifecycleMailService service = new LifecycleMailService(new LifecycleTemplateCatalog(), new InfraiEmailClient(config.apiKey()));
        if (!"infrai".equals(config.senderMode())) throw new IllegalStateException("MAIL_PROVIDER must be infrai for this demo");
        System.out.println("sent message_id=" + service.deliver(event));
    }
}
