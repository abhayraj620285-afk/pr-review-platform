package com.prbot.webhook;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/webhooks")
public class WebhookController {

    private final SignatureValidator validator;
    private final WebhookService service;

    public WebhookController(SignatureValidator validator, WebhookService service) {
        this.validator = validator;
        this.service = service;
    }

    @PostMapping("/github")
    public ResponseEntity<String> receive(
            @RequestBody String rawBody,   // must stay a raw String: the signature covers the exact bytes
            @RequestHeader(value = "X-Hub-Signature-256", required = false) String signature,
            @RequestHeader(value = "X-GitHub-Event", required = false) String event,
            @RequestHeader(value = "X-GitHub-Delivery", required = false) String deliveryId) throws Exception {

        if (!validator.isValid(rawBody, signature)) {
            return ResponseEntity.status(401).body("invalid signature");
        }
        if ("ping".equals(event)) {
            return ResponseEntity.ok("pong");
        }
        if (!"pull_request".equals(event) || deliveryId == null) {
            return ResponseEntity.ok("ignored");
        }

        return ResponseEntity.ok(service.handlePullRequest(deliveryId, rawBody).name().toLowerCase());
    }
}