package legalmail;

import java.io.IOException;

public final class LifecycleMailService {
    private final LifecycleTemplateCatalog catalog;
    private final InfraiEmailClient client;

    public LifecycleMailService(LifecycleTemplateCatalog catalog, InfraiEmailClient client) {
        this.catalog = catalog;
        this.client = client;
    }

    public String deliver(LifecycleEvent event) throws IOException, InterruptedException {
        LifecycleTemplateCatalog.MailTemplate template = catalog.select(event);
        return client.send(event.recipient(), template.subject(), template.body());
    }
}
