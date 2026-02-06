package utils;

import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class JsonUtils {

    private static Path resolvePath(String filePath) {
        Path direct = Paths.get(filePath);
        if (Files.exists(direct)) return direct;

        if (filePath.startsWith("data/")) {
            Path userDir = Paths.get(System.getProperty("user.dir"));
            Path candidate = userDir.resolve(filePath);
            if (Files.exists(candidate)) return candidate;

            Path cur = userDir;
            for (int i = 0; i < 4 && cur != null; i++) {
                Path tryPath = cur.resolve(filePath);
                if (Files.exists(tryPath)) return tryPath;
                cur = cur.getParent();
            }
        }

        return direct;
    }

    // ---------- READ RAW FILE ----------
    public static String readFile(String filePath) {
        try {
            Path path = resolvePath(filePath);
            if (!Files.exists(path)) return null;
            return Files.readString(path);
        } catch (IOException e) {
            System.out.println("❌ Error reading file: " + filePath);
            return null;
        }
    }

    // ---------- WRITE RAW FILE ----------
    public static void writeFile(String filePath, String content) {
        try {
            Path path = resolvePath(filePath);
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(path, content);
        } catch (IOException e) {
            System.out.println("❌ Error writing file: " + filePath);
        }
    }

    // ---------- READ JSON OBJECT ----------
    public static JSONObject readJSON(String filePath) {
        String content = readFile(filePath);
        if (content == null || content.isEmpty()) return null;
        return new JSONObject(content);
    }
}
