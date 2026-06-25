package com.goibibo.framework.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.InputStream;

public class JsonUtils {

    private static final Logger log = LogManager.getLogger(JsonUtils.class);
    private static final ObjectMapper mapper = new ObjectMapper();

    public static JsonNode readJsonFile(String fileName) {
        try (InputStream is = JsonUtils.class.getClassLoader().getResourceAsStream(fileName)) {
            if (is == null) {
                throw new RuntimeException("JSON file not found: " + fileName);
            }
            JsonNode node = mapper.readTree(is);
            log.info("Loaded JSON test data from {}", fileName);
            return node;
        } catch (Exception e) {
            log.error("Failed to read JSON file {}", fileName, e);
            throw new RuntimeException(e);
        }
    }

    public static String getString(JsonNode root, String path, String defaultValue) {
        JsonNode node = root.at(path);
        return node.isMissingNode() || node.isNull() ? defaultValue : node.asText();
    }
}
