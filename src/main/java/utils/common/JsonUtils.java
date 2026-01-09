package utils.common;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;

public class JsonUtils {
    private static final Logger logger = LoggerUtils.getLogger(JsonUtils.class);
    
    /**
     * Reads a JSON file and returns its contents as a JSONObject
     * @param filePath Path to the JSON file
     * @return JSONObject containing the JSON data
     */
    public static JSONObject readJsonFile(String filePath) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                throw new RuntimeException("JSON file not found at path: " + filePath);
            }
            
            InputStream is = new FileInputStream(file);
            JSONTokener tokener = new JSONTokener(is);
            return new JSONObject(tokener);
        } catch (Exception e) {
            throw new RuntimeException("Failed to read JSON file: " + filePath, e);
        }
    }

    /**
     * Writes a JSONObject to a JSON file
     * @param filePath Path to the JSON file
     * @param json JSONObject to write
     */
    public static void writeJsonFile(String filePath, JSONObject json) {
        try {
            File file = new File(filePath);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(json.toString(2).getBytes());
                fos.flush();
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to write JSON file: " + filePath, e);
        }
    }


    /**
     * Gets a string value from a JSONObject
     * @param json JSONObject to read from
     * @param key Key to get the value for
     * @return String value
     */
    public static String getString(JSONObject json, String key) {
        try {
            return json.getString(key);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get string value for key: " + key, e);
        }
    }

    /**
     * Gets a boolean value from a JSONObject
     * @param json JSONObject to read from
     * @param key Key to get the value for
     * @return boolean value
     */
    public static boolean getBoolean(JSONObject json, String key) {
        try {
            return json.getBoolean(key);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get boolean value for key: " + key, e);
        }
    }
    
    /**
     * Gets an integer value from a JSONObject
     * @param json JSONObject to read from
     * @param key Key to get the value for
     * @return Integer value
     */
    public static int getInt(JSONObject json, String key) {
        try {
            return json.getInt(key);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get integer value for key: " + key, e);
        }
    }
    
    /**
     * Gets a double value from a JSONObject
     * @param json JSONObject to read from
     * @param key Key to get the value for
     * @return Double value
     */
    public static double getDouble(JSONObject json, String key) {
        try {
            return json.getDouble(key);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get double value for key: " + key, e);
        }
    }

    /**
     * Gets a nested JSONObject from a JSONObject
     * @param json Parent JSONObject
     * @param key Key to get the nested object for
     * @return Nested JSONObject
     */
    public static JSONObject getJSONObject(JSONObject json, String key) {
        try {
            return json.getJSONObject(key);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get JSONObject for key: " + key, e);
        }
    }

    /**
     * Gets a JSONArray from a JSONObject
     * @param json JSONObject to read from
     * @param key Key to get the array for
     * @return JSONArray value
     */
    public static JSONArray getJSONArray(JSONObject json, String key) {
        try {
            return json.getJSONArray(key);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get JSONArray for key: " + key, e);
        }
    }

    /**
     * Checks if a key exists in a JSONObject
     * @param json JSONObject to check
     * @param key Key to check for
     * @return true if key exists, false otherwise
     */
    public static boolean hasKey(JSONObject json, String key) {
        return json.has(key);
    }
    
    /**
     * Extracts a value from a nested path in a JSONObject
     * @param json Root JSONObject
     * @param path Dot-separated path to the value (e.g., "property.list.firstProperty.title")
     * @return The JSONObject at the given path, or null if not found
     */
    public static JSONObject getNestedObject(JSONObject json, String path) {
        String[] parts = path.split("\\.");
        JSONObject current = json;
        
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i];
            if (!current.has(part)) {
                return null;
            }
            
            if (i == parts.length - 1) {
                if (current.get(part) instanceof JSONObject) {
                    return current.getJSONObject(part);
                } else {
                    return null;
                }
            } else {
                current = current.getJSONObject(part);
            }
        }
        
        return null;
    }
    
    /**
     * Gets a string value from a nested path in a JSONObject
     * @param json Root JSONObject
     * @param path Dot-separated path to the value
     * @return String value at the path, or null if not found
     */
    public static String getStringFromPath(JSONObject json, String path) {
        try {
            String[] parts = path.split("\\.");
            JSONObject current = json;
            
            for (int i = 0; i < parts.length - 1; i++) {
                current = current.getJSONObject(parts[i]);
            }
            
            return current.getString(parts[parts.length - 1]);
        } catch (Exception e) {
            logger.warn("Failed to get string at path: {}", path);
            return null;
        }
    }
    
    /**
     * Gets an integer value from a nested path in a JSONObject
     * @param json Root JSONObject
     * @param path Dot-separated path to the value
     * @return Integer value at the path, or null if not found
     */
    public static Integer getIntFromPath(JSONObject json, String path) {
        try {
            String[] parts = path.split("\\.");
            JSONObject current = json;
            
            for (int i = 0; i < parts.length - 1; i++) {
                current = current.getJSONObject(parts[i]);
            }
            
            return current.getInt(parts[parts.length - 1]);
        } catch (Exception e) {
            logger.warn("Failed to get integer at path: {}", path);
            return null;
        }
    }
    
    /**
     * Gets a double value from a nested path in a JSONObject
     * @param json Root JSONObject
     * @param path Dot-separated path to the value
     * @return Double value at the path, or null if not found
     */
    public static Double getDoubleFromPath(JSONObject json, String path) {
        try {
            String[] parts = path.split("\\.");
            JSONObject current = json;
            
            for (int i = 0; i < parts.length - 1; i++) {
                current = current.getJSONObject(parts[i]);
            }
            
            return current.getDouble(parts[parts.length - 1]);
        } catch (Exception e) {
            logger.warn("Failed to get double at path: {}", path);
            return null;
        }
    }
    
    /**
     * Gets a boolean value from a nested path in a JSONObject
     * @param json Root JSONObject
     * @param path Dot-separated path to the value
     * @return Boolean value at the path, or null if not found
     */
    public static Boolean getBooleanFromPath(JSONObject json, String path) {
        try {
            String[] parts = path.split("\\.");
            JSONObject current = json;
            
            for (int i = 0; i < parts.length - 1; i++) {
                current = current.getJSONObject(parts[i]);
            }
            
            return current.getBoolean(parts[parts.length - 1]);
        } catch (Exception e) {
            logger.warn("Failed to get boolean at path: {}", path);
            return null;
        }
    }
    
    /**
     * Gets a map of values from a nested path in a JSONObject
     * @param json Root JSONObject
     * @param path Dot-separated path to the object
     * @return Map of values, or empty map if not found
     */
    public static Map<String, Object> getMapFromPath(JSONObject json, String path) {
        try {
            String[] parts = path.split("\\.");
            JSONObject current = json;
            
            for (int i = 0; i < parts.length; i++) {
                current = current.getJSONObject(parts[i]);
            }
            
            Map<String, Object> result = new HashMap<>();
            final JSONObject finalCurrent = current;
            finalCurrent.keys().forEachRemaining(key -> {
                Object value = finalCurrent.get(key.toString());
                result.put(key.toString(), value);
            });
            
            return result;
        } catch (Exception e) {
            logger.warn("Failed to get map at path: {}", path);
            return new HashMap<>();
        }
    }

    /**
     * Loads test data from a JSON file and converts it to the specified class type
     * @param filePath Path to the JSON file relative to src/test/resources
     * @param key Key in the JSON file to get the data for
     * @param clazz Class type to convert the JSON data to
     * @param <T> Type of the class
     * @return Object of the specified class type
     */
    public static <T> T loadTestData(String filePath, String key, Class<T> clazz) {
        try {
            String fullPath = "src/test/resources/" + filePath;
            JSONObject json = readJsonFile(fullPath);
            JSONObject data = json.getJSONObject(key);
            return new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(data.toString(), clazz);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load test data from: " + filePath, e);
        }
    }

    /**
     * Reads the first value from a JSONArray in a file under src/test/resources without removing it
     * @param relativeFilePath File path relative to src/test/resources
     * @param arrayKey The key of the JSONArray
     * @return The first value as Object
     */
    public static synchronized Object getFirstFromArrayFile(String relativeFilePath, String arrayKey) {
        String fullPath = "src/test/resources/" + relativeFilePath;
        JSONObject json = readJsonFile(fullPath);
        JSONArray array = getJSONArray(json, arrayKey);
        if (array.length() == 0) {
            throw new RuntimeException("Array '" + arrayKey + "' is empty in file: " + relativeFilePath);
        }
        return array.get(0);
    }

    /**
     * Removes a specific value from a JSONArray in a file under src/test/resources and writes the file back
     * @param relativeFilePath File path relative to src/test/resources
     * @param arrayKey The key of the JSONArray
     * @param value The value to remove
     */
    public static synchronized void removeValueFromArrayFile(String relativeFilePath, String arrayKey, Object value) {
        String fullPath = "src/test/resources/" + relativeFilePath;
        JSONObject json = readJsonFile(fullPath);
        JSONArray array = getJSONArray(json, arrayKey);

        int indexToRemove = -1;
        for (int i = 0; i < array.length(); i++) {
            Object current = array.get(i);
            if (String.valueOf(current).equals(String.valueOf(value))) {
                indexToRemove = i;
                break;
            }
        }

        if (indexToRemove == -1) {
            logger.warn("Value {} not found in array '{}' for file {}", value, arrayKey, relativeFilePath);
            return;
        }

        array.remove(indexToRemove);
        json.put(arrayKey, array);
        writeJsonFile(fullPath, json);
    }
} 