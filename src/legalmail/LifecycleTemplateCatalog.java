package legalmail;

public final class LifecycleTemplateCatalog {
    public MailTemplate select(LifecycleEvent event) {
        return switch (event.kind()) {
            case "MATTER_INTAKE" -> new MailTemplate("Matter intake received: " + event.matterId(),
                    "We received matter " + event.matterId() + " and will review the intake.");
            case "SIGNED_DOCUMENT" -> new MailTemplate("Signed document ready: " + event.matterId(),
                    "The signed document " + event.documentName() + " is ready for matter " + event.matterId() + ".");
            case "DEADLINE_FOLLOW_UP" -> new MailTemplate("Deadline follow-up: " + event.matterId(),
                    "Please review the deadline " + event.deadline() + " for matter " + event.matterId() + ".");
            default -> throw new IllegalArgumentException("Unsupported lifecycle event: " + event.kind());
        };
    }

    public record MailTemplate(String subject, String body) {}
}
