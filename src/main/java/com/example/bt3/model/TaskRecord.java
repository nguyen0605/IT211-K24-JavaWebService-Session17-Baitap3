package com.example.bt3.model;

import java.util.UUID;

public record TaskRecord(UUID taskId, String ownerUsername, String creatorUsername) {
}
