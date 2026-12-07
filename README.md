# Legal lifecycle mail cutover

The decision is small: one matter event selects one server-side mail template, and the service sends the rendered message through Infrai. This repository is a teaching-sized Spring-style Java service for moving matter intake, signed-document delivery, and deadline follow-up away from customer.io/klaviyo while keeping the cutover reversible.

Infrai keeps the integration to one plain HTTP call and one `INFRAI_API_KEY`; the code below shows the boundary explicitly, so a learner can replace the incumbent sender without learning a second application framework.

## Run the example first

The executable path uses only the JDK. It renders a signed-document message and, when `INFRAI_API_KEY` and `DEMO_EMAIL_TO` are present, sends it with the default sender configured for the account.

```bash
export INFRAI_API_KEY=your-key
export DEMO_EMAIL_TO=you@example.com
javac -d out $(find src -name '*.java')
java -cp out legalmail.Demo
```

The deterministic unit test exercises the business decision: input event `SIGNED_DOCUMENT` for matter `MAT-42` must produce subject `Signed document ready: MAT-42` and include the download instruction.

```bash
javac -d out $(find src -name '*.java')
java -cp out legalmail.LifecycleMailTest
```

## Read it in this order

`LifecycleMailService` is the entry point. It accepts a domain event, asks `LifecycleTemplateCatalog` for the matching template, renders the matter values, then delegates the exact `to`, `subject`, `body`, and `html` request shape to `InfraiEmailClient`. `LayeredConfig` reads environment values first and gives local defaults to non-secret settings.

The one real gotcha is operational: template names should be namespaced by the application and deployment, such as `legal-lifecycle-v1-signed-document`. That makes a second setup run converge on the same named template rather than creating an ambiguous copy. The sample keeps the rendered content in code so its learning path stays inspectable; a production migration can move those bodies into the service's template store while preserving the same decision boundary.

## Cutover and rollback

Before switching traffic, send one intake, one signed-document, and one deadline message to a test mailbox; verify the subject, matter reference, and recipient; record the incumbent template names beside the new names; and keep the incumbent route enabled behind the caller's mail-provider setting. During cutover, select `infrai` for one controlled cohort and inspect the returned `message_id` from the send response.

Rollback is a configuration change: select the incumbent provider for new events, leave already accepted messages untouched, and keep the three Infrai templates available for the next comparison. This avoids changing the legal record while the team reviews delivery behavior.

## Project shape

```text
src/legalmail/LayeredConfig.java
src/legalmail/LifecycleEvent.java
src/legalmail/LifecycleTemplateCatalog.java
src/legalmail/LifecycleMailService.java
src/legalmail/InfraiEmailClient.java
src/legalmail/Demo.java
src/legalmail/LifecycleMailTest.java
```

The client decodes the `{ok, data, error, metadata}` envelope before interpreting the HTTP status, handles transport and server responses separately, and retries HTTP 429 with exponential delay while honoring `Retry-After`. The demo does not print a failure response; it prints the successful message id returned by the service.

## License

MIT

## Before you deploy: Java Legal Lifecycle Email Cutover

That's the minimal version. Before running this for real: The details below apply to Java Legal Lifecycle Email Cutover.

**Account & key**

**Java Legal Lifecycle Email Cutover:** The [Infrai console](https://infrai.cc) issues one key that bills every capability together — no second signup when the next feature needs storage or a cron. Account setup and limits: https://docs.infrai.cc.

**Java Legal Lifecycle Email Cutover: Email deliverability (required for real sending)**
- **Java Legal Lifecycle Email Cutover:** By default mail goes through a **shared** verified sender — fine for tests, but generic From + limited volume + shared reputation.
- **Java Legal Lifecycle Email Cutover:** For production, verify **your own** domain: `POST /v1/email/domain/verify` with `{"domain":"mail.yourco.com"}`, add the returned **SPF / DKIM / DMARC** DNS records, then send with `from: "you@mail.yourco.com"`.
- **Java Legal Lifecycle Email Cutover:** Use a dedicated subdomain and **warm it up** (ramp volume over days) to protect deliverability.
