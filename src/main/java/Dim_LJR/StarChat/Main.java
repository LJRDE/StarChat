package Dim_LJR.StarChat;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.util.Properties;

public class Main {
    public static void main(String[] args) {
        // 设置界面风格
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            // 设置UI字体
            Font uiFont = new Font("Microsoft YaHei", Font.PLAIN, 12);
            UIManager.put("Button.font", uiFont);
            UIManager.put("Label.font", uiFont);
            UIManager.put("TextField.font", uiFont);
            UIManager.put("TextArea.font", uiFont);
            UIManager.put("List.font", uiFont);

        } catch (Exception e) {
            System.out.println("设置界面风格失败: " + e.getMessage());
        }

        // 从配置文件读取API Key
        String apiKey = loadApiKey();

        if (apiKey == null || apiKey.trim().isEmpty()) {
            // 如果配置文件没有API Key，让用户输入
            apiKey = JOptionPane.showInputDialog(
                    null,
                    "<html><div style='width: 300px;'>" +
                            "请输入DeepSeek API Key：<br><br>" +
                            "1. 访问 <a href='https://platform.deepseek.com/'>DeepSeek官网</a><br>" +
                            "2. 注册/登录后获取API Key<br>" +
                            "3. 在此输入您的API Key</div></html>",
                    "API Key配置",
                    JOptionPane.QUESTION_MESSAGE
            );

            if (apiKey == null || apiKey.trim().isEmpty()) {
                JOptionPane.showMessageDialog(
                        null,
                        "<html><div style='width: 300px;'>" +
                                "需要API Key才能使用聊天功能！<br><br>" +
                                "请访问以下链接获取API Key：<br>" +
                                "<a href='https://platform.deepseek.com/'>https://platform.deepseek.com/</a><br><br>" +
                                "获取后重新运行程序。</div></html>",
                        "错误",
                        JOptionPane.ERROR_MESSAGE
                );
                System.exit(0);
            } else {
                // 保存API Key到配置文件
                saveApiKey(apiKey.trim());
            }
        }

        // 启动聊天客户端
        String finalApiKey = apiKey;
        SwingUtilities.invokeLater(() -> {
            try {
                ChatClient client = new ChatClient(finalApiKey);
                client.setVisible(true);

                // 显示欢迎信息
                JOptionPane.showMessageDialog(
                        client,
                        "<html><div style='width: 350px;'>" +
                                "<h3>欢迎使用 DeepSeek Chat Client！</h3>" +
                                "<p><b>使用说明：</b></p>" +
                                "<ul>" +
                                "<li>在下方输入框输入消息，按Enter或点击发送按钮</li>" +
                                "<li>点击'清空聊天'可以清除所有记录</li>" +
                                "<li>点击'设置API Key'可以更新API Key</li>" +
                                "<li>窗口关闭时会自动保存聊天记录到文件</li>" +
                                "</ul>" +
                                "<p><b>注意事项：</b></p>" +
                                "<ul>" +
                                "<li>请确保API Key有效且有足够余额</li>" +
                                "<li>请妥善保管您的API Key</li>" +
                                "</ul></div></html>",
                        "欢迎使用",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(
                        null,
                        "启动程序失败: " + e.getMessage(),
                        "错误",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }

    private static String loadApiKey() {
        try {
            File configFile = new File("config.properties");
            if (!configFile.exists()) {
                return "";
            }

            Properties prop = new Properties();
            try (FileInputStream input = new FileInputStream(configFile)) {
                prop.load(input);
                String apiKey = prop.getProperty("api_key", "");
                if (apiKey.isEmpty()) {
                    return "";
                }
                return apiKey;
            }
        } catch (Exception e) {
            System.out.println("读取配置文件失败: " + e.getMessage());
            return "";
        }
    }

    private static void saveApiKey(String apiKey) {
        try {
            Properties prop = new Properties();
            prop.setProperty("api_key", apiKey);

            // 可以添加其他配置
            prop.setProperty("last_used", java.time.LocalDateTime.now().toString());

            try (java.io.FileOutputStream output = new java.io.FileOutputStream("config.properties")) {
                prop.store(output, "DeepSeek Chat Client Configuration");
                System.out.println("API Key已保存到配置文件");
            }
        } catch (Exception e) {
            System.out.println("保存配置文件失败: " + e.getMessage());
        }
    }
}