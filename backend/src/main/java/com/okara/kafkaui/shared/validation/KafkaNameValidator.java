package com.okara.kafkaui.shared.validation;

import java.util.regex.Pattern;

/**
 * Validations réutilisables pour les identifiants Kafka (noms de topics, groupes de consommateurs, etc.).
 * Empêche notamment toute injection d'options CLI (valeurs commençant par '-').
 */
public final class KafkaNameValidator {

    private static final int MAX_TOPIC_NAME_LENGTH = 249;
    private static final int MAX_GROUP_ID_LENGTH = 255;
    private static final Pattern VALID_TOPIC_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]+$");
    private static final Pattern VALID_GROUP_PATTERN = Pattern.compile("^[a-zA-Z0-9._:@/-]+$");

    private KafkaNameValidator() {
    }

    public static String validateTopicName(String topicName) {
        if (topicName == null || topicName.isBlank()) {
            throw new IllegalArgumentException("Le nom du topic est obligatoire.");
        }

        String trimmed = topicName.trim();
        if (trimmed.length() > MAX_TOPIC_NAME_LENGTH) {
            throw new IllegalArgumentException("Le nom du topic ne peut pas dépasser 249 caractères.");
        }
        if (".".equals(trimmed) || "..".equals(trimmed)) {
            throw new IllegalArgumentException("Le nom du topic ne peut pas être '.' ou '..'.");
        }
        if (trimmed.startsWith("-")) {
            throw new IllegalArgumentException("Le nom du topic ne peut pas commencer par '-'.");
        }
        if (!VALID_TOPIC_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException(
                    "Le nom du topic ne peut contenir que des lettres, chiffres, '.', '_' et '-'."
            );
        }
        return trimmed;
    }

    public static String validateGroupId(String groupId) {
        if (groupId == null || groupId.isBlank()) {
            throw new IllegalArgumentException("L'identifiant du consumer group est obligatoire.");
        }

        String trimmed = groupId.trim();
        if (trimmed.length() > MAX_GROUP_ID_LENGTH) {
            throw new IllegalArgumentException("L'identifiant du consumer group ne peut pas dépasser 255 caractères.");
        }
        if (trimmed.startsWith("-")) {
            throw new IllegalArgumentException("L'identifiant du consumer group ne peut pas commencer par '-'.");
        }
        if (!VALID_GROUP_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException(
                    "L'identifiant du consumer group contient des caractères non autorisés."
            );
        }
        return trimmed;
    }
}
