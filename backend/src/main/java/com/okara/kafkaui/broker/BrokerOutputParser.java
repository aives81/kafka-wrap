package com.okara.kafkaui.broker;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parseur des sorties CLI de `kafka-broker-api-versions.sh` et `kafka-metadata-quorum.sh`.
 */
@Component
public class BrokerOutputParser {

    // Exemple : kafka:9092 (id: 1 rack: null) -> (
    private static final Pattern BROKER_HEADER = Pattern.compile(
            "^([^:\\s]+):(\\d+)\\s+\\(id:\\s*(-?\\d+)\\s+rack:\\s*([^)]+)\\)\\s*->\\s*\\("
    );

    private static final Pattern API_VERSION_ENTRY = Pattern.compile("[A-Za-z0-9_]+\\(\\d+\\):");
    private static final Pattern INT_PATTERN = Pattern.compile("\\d+");

    public List<Broker> parseBrokerApiVersions(String output) {
        List<Broker> brokers = new ArrayList<>();
        if (output == null || output.isBlank()) {
            return brokers;
        }

        String[] lines = output.split("\\R");
        Integer currentId = null;
        String currentHost = null;
        int currentPort = 0;
        String currentRack = null;
        int apiCount = 0;

        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }

            Matcher headerMatcher = BROKER_HEADER.matcher(line);
            if (headerMatcher.find()) {
                if (currentId != null) {
                    brokers.add(new Broker(currentId, currentHost, currentPort, currentRack, apiCount));
                }
                currentHost = headerMatcher.group(1);
                currentPort = Integer.parseInt(headerMatcher.group(2));
                currentId = Integer.parseInt(headerMatcher.group(3));
                String rackVal = headerMatcher.group(4).trim();
                currentRack = "null".equalsIgnoreCase(rackVal) ? null : rackVal;
                apiCount = 0;
                continue;
            }

            if (currentId != null) {
                Matcher apiMatcher = API_VERSION_ENTRY.matcher(line);
                while (apiMatcher.find()) {
                    apiCount++;
                }
            }
        }

        if (currentId != null) {
            brokers.add(new Broker(currentId, currentHost, currentPort, currentRack, apiCount));
        }

        return brokers;
    }

    public Broker.QuorumInfo parseQuorumStatus(String output) {
        String clusterId = null;
        Integer leaderId = null;
        Integer leaderEpoch = null;
        Long highWatermark = null;
        List<Integer> voters = new ArrayList<>();
        List<Integer> observers = new ArrayList<>();

        if (output == null || output.isBlank()) {
            return new Broker.QuorumInfo(null, null, null, null, voters, observers);
        }

        for (String rawLine : output.split("\\R")) {
            String line = rawLine.trim();
            int colonIdx = line.indexOf(':');
            if (colonIdx <= 0) {
                continue;
            }

            String key = line.substring(0, colonIdx).trim();
            String value = line.substring(colonIdx + 1).trim();

            switch (key) {
                case "ClusterId" -> clusterId = value;
                case "LeaderId" -> leaderId = parseIntSafe(value);
                case "LeaderEpoch" -> leaderEpoch = parseIntSafe(value);
                case "HighWatermark" -> highWatermark = parseLongSafe(value);
                case "CurrentVoters" -> voters = parseNodeIdList(value);
                case "CurrentObservers" -> observers = parseNodeIdList(value);
                default -> {
                }
            }
        }

        return new Broker.QuorumInfo(clusterId, leaderId, leaderEpoch, highWatermark, voters, observers);
    }

    private Integer parseIntSafe(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Long parseLongSafe(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private List<Integer> parseNodeIdList(String value) {
        List<Integer> ids = new ArrayList<>();
        if (value == null || value.isBlank() || "[]".equals(value.trim())) {
            return ids;
        }

        // Format Kafka 3.9+ JSON: [{"id": 1, "directoryId": "..."}]
        Pattern jsonIdPattern = Pattern.compile("\"id\"\\s*:\\s*(\\d+)");
        Matcher jsonMatcher = jsonIdPattern.matcher(value);
        while (jsonMatcher.find()) {
            ids.add(Integer.parseInt(jsonMatcher.group(1)));
        }
        if (!ids.isEmpty()) {
            return ids;
        }

        // Format simple : [1, 2, 3]
        Matcher intMatcher = INT_PATTERN.matcher(value);
        while (intMatcher.find()) {
            ids.add(Integer.parseInt(intMatcher.group()));
        }
        return ids;
    }
}
