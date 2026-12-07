package legalmail;

public record LifecycleEvent(String kind, String matterId, String recipient, String documentName, String deadline) {
    public static LifecycleEvent intake(String matterId, String recipient) {
        return new LifecycleEvent("MATTER_INTAKE", matterId, recipient, "", "");
    }

    public static LifecycleEvent signedDocument(String matterId, String recipient, String documentName) {
        return new LifecycleEvent("SIGNED_DOCUMENT", matterId, recipient, documentName, "");
    }

    public static LifecycleEvent deadlineFollowUp(String matterId, String recipient, String deadline) {
        return new LifecycleEvent("DEADLINE_FOLLOW_UP", matterId, recipient, "", deadline);
    }
}
