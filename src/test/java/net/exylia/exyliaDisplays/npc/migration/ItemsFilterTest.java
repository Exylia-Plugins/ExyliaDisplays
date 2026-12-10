package net.exylia.exyliaDisplays.npc.migration;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** An imported item reads the shapes items are written in, and nothing else. */
class ItemsFilterTest {

    private static Object roundTrip(Object value) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(value);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            in.setObjectInputFilter(NpcImport.ITEMS_FILTER);
            return in.readObject();
        }
    }

    @Test
    void itemShapedDataReadsAndAnythingElseIsRefused() throws Exception {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("type", "DIAMOND_SWORD");
        item.put("meta", Map.of("lore", List.of("a"), "custom", new byte[]{1}));
        assertEquals("DIAMOND_SWORD", ((Map<?, ?>) roundTrip(item)).get("type"));
        assertThrows(InvalidClassException.class, () -> roundTrip(new java.net.URL("http://example.invalid/")));
    }
}
