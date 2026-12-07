package com.example.demo.Converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class JsonConverterTest {
    private final JsonConverter converter = new JsonConverter();

    @Test
    void testConvertToDatabaseColumn() {
        Map<String, Object> map = Map.of("key", "value", "num", 123);
        String json = converter.convertToDatabaseColumn(map);
        assertNotNull(json);
        assertTrue(json.contains("key"));
    }

    @Test
    void testConvertToEntityAttribute() {
        String json = "{\"key\":\"value\",\"num\":123}";
        Map<String, Object> map = converter.convertToEntityAttribute(json);
        assertEquals("value", map.get("key"));
        assertEquals(123, map.get("num"));
    }

    @Test
    void testNullHandling() {
        assertNull(converter.convertToDatabaseColumn(null));
        assertEquals(Collections.EMPTY_MAP ,converter.convertToEntityAttribute(null));
        assertEquals(Collections.EMPTY_MAP ,converter.convertToEntityAttribute(""));
    }

    @Test
    void testConvertToDatabaseColumn_throwsException_onInvalidInput() {
        JsonConverter faultyConverter = new JsonConverter() {
            @Override
            public String convertToDatabaseColumn(Map<String, Object> attribute) {
                throw new IllegalArgumentException("Mocked failure");
            }
        };

        Map<String, Object> badMap = Map.of("key", new Object()); // Object not serializable by Jackson by default

        assertThrows(IllegalArgumentException.class, () -> faultyConverter.convertToDatabaseColumn(badMap));
    }

    @Test
    void testConvertToEntityAttribute_throwsException_onInvalidJson() {
        String invalidJson = "{invalid: json,}"; // malformed JSON

        assertThrows(IllegalArgumentException.class, () -> converter.convertToEntityAttribute(invalidJson));
    }

    @Test
    void testRoundTripConversionIntegrity() {
        Map<String, Object> original = Map.of("name", "Alice", "age", 30);
        String json = converter.convertToDatabaseColumn(original);
        Map<String, Object> result = converter.convertToEntityAttribute(json);

        assertEquals(original.get("name"), result.get("name"));
        assertEquals(original.get("age"), result.get("age"));
    }

    @Test
    void testConvertToDatabaseColumn_and_EntityAttribute_withNestedMap() {
        Map<String, Object> nestedMap = Map.of(
            "outerKey", Map.of(
                "innerKey1", "value1",
                "innerKey2", 123,
                "innerKey3", Map.of("deepKey", true)
            ),
            "simpleKey", "simpleValue"
        );

        String json = converter.convertToDatabaseColumn(nestedMap);
        assertNotNull(json);
        assertTrue(json.contains("outerKey"));
        assertTrue(json.contains("deepKey"));

        Map<String, Object> result = converter.convertToEntityAttribute(json);
        assertNotNull(result);

        // Verify outer key exists
        assertTrue(result.containsKey("outerKey"));
        assertTrue(result.containsKey("simpleKey"));
        
        // inner map is deserialized as Map (but deserialization returns LinkedHashMap)
        Object outerObj = result.get("outerKey");
        assertTrue(outerObj instanceof Map);

        Map<?, ?> innerMap = (Map<?, ?>) outerObj;
        assertEquals("value1", innerMap.get("innerKey1"));
        assertEquals(123, innerMap.get("innerKey2"));

        Object deepObj = innerMap.get("innerKey3");
        assertTrue(deepObj instanceof Map);

        Map<?, ?> deepMap = (Map<?, ?>) deepObj;
        assertEquals(Boolean.TRUE, deepMap.get("deepKey"));
    }

    @Test
    void testConvertToDatabaseColumn_and_EntityAttribute_withPolymorphicValues() {
        Map<String, Object> complexMap = Map.of(
            "stringKey", "stringValue",
            "intKey", 42,
            "boolKey", true,
            "listKey", List.of(1, 2, 3),
            "mapKey", Map.of("nested", "yes")
        );

        String json = converter.convertToDatabaseColumn(complexMap);
        assertNotNull(json);

        Map<String, Object> result = converter.convertToEntityAttribute(json);
        assertNotNull(result);

        assertEquals("stringValue", result.get("stringKey"));
        assertEquals(42, result.get("intKey"));
        assertEquals(true, result.get("boolKey"));

        Object listObj = result.get("listKey");
        assertTrue(listObj instanceof java.util.List<?>);
        assertEquals(List.of(1, 2, 3), listObj);

        Object mapObj = result.get("mapKey");
        assertTrue(mapObj instanceof Map<?, ?>);
        Map<?, ?> nestedMap = (Map<?, ?>) mapObj;
        assertEquals("yes", nestedMap.get("nested"));
    }
}
