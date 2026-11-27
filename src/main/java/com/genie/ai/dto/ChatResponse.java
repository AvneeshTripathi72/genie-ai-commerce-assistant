package com.genie.ai.dto;

import java.time.Instant;

/**
 * Structured response payload for HTTP chat interactions.
 */
public class ChatResponse {

    private String reply;
    private String source;
    private Instant timestamp;

    public ChatResponse() {
    }

    public ChatResponse(String reply, String source) {
        this.reply = reply;
        this.source = source;
        this.timestamp = Instant.now();
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}
