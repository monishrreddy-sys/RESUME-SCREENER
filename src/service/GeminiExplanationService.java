
package service;

import model.CandidateScore;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GeminiExplanationService {

    private static final String API_URL =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent";

    private final HttpClient client = HttpClient.newHttpClient();

    public String generateExplanation(CandidateScore result) {

        String apiKey = System.getenv("GOOGLE_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            System.out.println("Gemini API key not found. Using fallback explanation.");
            return fallbackExplanation(result);
        }

        try {
            String prompt = """
        You are an assistant for an HR resume screening application.

        Explain the candidate's screening results using only the data below.

        Final score: %s out of 10
        Matched mandatory skills: %s
        Missing mandatory skills: %s
        Matched optional skills: %s

        Rules:
        1. Write exactly two concise sentences.
        2. Mention the mandatory skills that matched.
        3. Clearly identify any missing mandatory skills.
        4. Mention optional skills separately from mandatory skills.
        5. Never describe a candidate as proficient, experienced, or an ideal
           match based only on keyword matches.
        6. Do not invent qualifications or change the score.
        7. If no mandatory skills are missing, explicitly say so.

        """.formatted(
        result.getFinalScore(),
        result.getMatchedMandatory(),
        result.getMissingMandatory(),
        result.getMatchedOptional()
          );

            String requestBody = """
                    {
                      "contents": [
                        {
                          "parts": [
                            {
                              "text": "%s"
                            }
                          ]
                        }
                      ],
                      "generationConfig": {
                        "temperature": 0.3,
                        "maxOutputTokens": 150
                      }
                    }
                    """.formatted(escapeJson(prompt));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                System.out.println(
                        "Gemini API error: HTTP " + response.statusCode()
                );
                return fallbackExplanation(result);
            }

            String explanation = extractResponseText(response.body());

            if (explanation == null || explanation.isBlank()) {
                return fallbackExplanation(result);
            }

            return explanation.trim();

        } catch (Exception e) {
            System.out.println("Gemini request failed: " + e.getMessage());
            return fallbackExplanation(result);
        }
    }

    private String fallbackExplanation(CandidateScore result) {

    String optionalText = result.getMatchedOptional().isEmpty()
            ? " No additional optional skills were identified."
            : " Additional matched skills include "
              + String.join(", ", result.getMatchedOptional()) + ".";

    if (!result.getMissingMandatory().isEmpty()) {
        return "The candidate matches "
                + result.getMatchedMandatory().size()
                + " mandatory skills but is missing "
                + String.join(", ", result.getMissingMandatory())
                + "." + optionalText;
    }

    return "The candidate matches all mandatory skills." + optionalText;
    }

    private String escapeJson(String text) {
        return text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private String extractResponseText(String json) {

        Pattern pattern = Pattern.compile(
                "\"text\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\""
        );

        Matcher matcher = pattern.matcher(json);

        if (matcher.find()) {
            return unescapeJson(matcher.group(1));
        }

        return null;
    }

    private String unescapeJson(String text) {

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {

            char current = text.charAt(i);

            if (current == '\\' && i + 1 < text.length()) {

                char next = text.charAt(++i);

                switch (next) {
                    case 'n' -> result.append('\n');
                    case 'r' -> result.append('\r');
                    case 't' -> result.append('\t');
                    case '"' -> result.append('"');
                    case '\\' -> result.append('\\');
                    case '/' -> result.append('/');
                    case 'b' -> result.append('\b');
                    case 'f' -> result.append('\f');

                    case 'u' -> {
                        if (i + 4 < text.length()) {
                            String hex = text.substring(i + 1, i + 5);
                            result.append((char) Integer.parseInt(hex, 16));
                            i += 4;
                        }
                    }

                    default -> result.append(next);
                }

            } else {
                result.append(current);
            }
        }

        return result.toString();
    }
}
