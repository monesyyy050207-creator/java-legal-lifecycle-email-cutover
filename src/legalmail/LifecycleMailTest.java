package legalmail;

public final class LifecycleMailTest {
    public static void main(String[] args) {
        LifecycleEvent event = LifecycleEvent.signedDocument("MAT-42", "reader@example.com", "order.pdf");
        LifecycleTemplateCatalog.MailTemplate template = new LifecycleTemplateCatalog().select(event);
        require(template.subject().equals("Signed document ready: MAT-42"), "signed-document subject");
        require(template.body().contains("order.pdf"), "document name in body");
        require(template.body().contains("MAT-42"), "matter id in body");
        System.out.println("LifecycleMailTest passed");
    }

    private static void require(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
    }
}
