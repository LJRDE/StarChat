package Dim_LJR.StarChat;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class DeepSeekAPI {
    private static final String API_URL = "https://api.deepseek.com/v1/chat/completions";
    private String apiKey;

    public DeepSeekAPI(String apiKey) {
        this.apiKey = apiKey;
    }

    public String sendMessage(String userMessage) throws Exception {
        URL url = new URL(API_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        // 设置请求头
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Authorization", "Bearer " + apiKey);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");
        conn.setDoOutput(true);
        conn.setConnectTimeout(10000); // 10秒连接超时
        conn.setReadTimeout(30000);    // 30秒读取超时

        // 构建JSON请求体
        String jsonInputString = String.format(
                "{\"model\":\"deepseek-chat\",\"messages\":[{\"role\":\"user\",\"content\":\"%s\"}],\"max_tokens\":2000,\"temperature\":0.7}",
                escapeJson(userMessage)
        );

        // 发送请求
        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        // 读取响应
        int responseCode = conn.getResponseCode();
        StringBuilder response = new StringBuilder();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(
                        (responseCode == 200) ? conn.getInputStream() : conn.getErrorStream(),
                        StandardCharsets.UTF_8))) {
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine);
            }
        }

        if (responseCode != 200) {
            throw new Exception("API调用失败: " + responseCode + " - " + response.toString());
        }

        // 手动解析JSON响应
        return parseJsonResponse(response.toString());
    }

    // 转义JSON字符串中的特殊字符
    private String escapeJson(String input) {
        if (input == null) return "";
        return input
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    // 简单JSON解析
    private String parseJsonResponse(String jsonResponse) {
        try {
            // 查找content字段
            int contentStart = jsonResponse.indexOf("\"content\":\"");
            if (contentStart == -1) {
                return "未找到回复内容";
            }

            contentStart += 11; // 移动到内容开始位置
            int contentEnd = contentStart;
            int bracketCount = 0;

            // 处理转义字符
            while (contentEnd < jsonResponse.length()) {
                char c = jsonResponse.charAt(contentEnd);
                if (c == '\\') {
                    // 跳过转义字符
                    contentEnd += 2;
                    continue;
                }
                if (c == '"' && bracketCount == 0) {
                    break;
                }
                if (c == '{') bracketCount++;
                if (c == '}') bracketCount--;
                contentEnd++;
            }

            if (contentEnd <= contentStart) {
                return "解析响应失败";
            }

            String content = jsonResponse.substring(contentStart, contentEnd);

            // 反转义
            content = content
                    .replace("\\n", "\n")
                    .replace("\\r", "\r")
                    .replace("\\t", "\t")
                    .replace("\\\"", "\"")
                    .replace("\\\\", "\\");

            return content;
        } catch (Exception e) {
            return "解析响应时出错: " + e.getMessage();
        }
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getApiKey() {
        return apiKey;
    }
}