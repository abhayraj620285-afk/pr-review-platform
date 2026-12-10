package com.prbot.webhook;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.prbot.common.events.EventEnvelope;
import com.prbot.common.events.PullRequestOpened;
import com.prbot.common.messaging.Messaging;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import java.util.Set;

@Service
public class WebhookService {
    private static final Logger log = LoggerFactory.getLogger(WebhookService.class);
    private static final Set<String> HANDLED_ACTIONS = Set.of("opened", "synchronize", "reopened");

    public enum Result { PUBLISHED, DUPLICATE, IGNORED }

    private final ProcessedDeliveryRepository deliveries;
    private final RabbitTemplate rabbit;
    private final ObjectMapper mapper;

    public WebhookService(ProcessedDeliveryRepository deliveries, RabbitTemplate rabbit, ObjectMapper mapper) {
        this.deliveries = deliveries;
        this.rabbit = rabbit;
        this.mapper = mapper;
    }

    public Result handlePullRequest(String deliveryId, String rawBody) throws Exception {
        JsonNode root = mapper.readTree(rawBody);

        String action = root.path("action").asText();
        if (!HANDLED_ACTIONS.contains(action)) return Result.IGNORED;

        // 1. Dedupe: the primary key makes this safe even if two copies arrive at once
        try {
            deliveries.saveAndFlush(new ProcessedDelivery(deliveryId));
        } catch (DataIntegrityViolationException e) {
            log.info("Duplicate delivery {} ignored", deliveryId);
            return Result.DUPLICATE;
        }

        // 2. Build the event
        String repo = root.path("repository").path("full_name").asText();
        int number = root.path("number").asInt();
        String sha = root.path("pull_request").path("head").path("sha").asText();
        String author = root.path("pull_request").path("user").path("login").asText();
        PullRequestOpened payload = new PullRequestOpened(repo, number, sha, author);

        String correlationId = repo + "#" + number + "#" + sha;

        // 3. Publish; if it fails, forget the delivery so GitHub's retry isn't wrongly deduped
        try {
            rabbit.convertAndSend(Messaging.EXCHANGE, Messaging.RK_PR_OPENED,
                    EventEnvelope.of(correlationId, "PullRequestOpened", payload));
        } catch (Exception e) {
            deliveries.deleteById(deliveryId);
            throw e;
        }
        log.info("[{}] published PullRequestOpened (action={})", correlationId, action);
        return Result.PUBLISHED;
    }
}