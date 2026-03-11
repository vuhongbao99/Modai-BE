package football.information.modai.util;

import com.fasterxml.jackson.databind.JsonNode;

public class JsonUtil {

    public static JsonNode safeGetWithChild(JsonNode jsonNode, String keyParent, String keyChild, int index) {
        if (jsonNode != null &&
                jsonNode.path(keyParent).isArray() &&
                jsonNode.path(keyParent).size() > index &&
                !jsonNode.path(keyParent).get(0).isMissingNode()) {

            JsonNode node = jsonNode.path(keyParent).get(0).path(keyChild);

            if (!node.isMissingNode()) {
                return node;
            }
        }
        // Return a default or null node if any intermediate step fails
        return null;
    }

    public static JsonNode safeGet(JsonNode jsonNode, String keyParent, int index) {
        if (jsonNode != null &&
                jsonNode.path(keyParent).isArray() &&
                jsonNode.path(keyParent).size() > index &&
                !jsonNode.path(keyParent).get(0).isMissingNode()) {

            JsonNode node = jsonNode.path(keyParent).get(0);

            if (!node.isMissingNode()) {
                return node;
            }
        }
        // Return a default or null node if any intermediate step fails
        return null;
    }
}
