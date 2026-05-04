package Dim_LJR.StarChat;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.border.Border;

public class ChatClient extends JFrame {
    private JTextArea chatArea;
    private JTextField inputField;
    private JButton sendButton;
    private DefaultListModel<Message> messageModel;
    private JList<Message> messageList;
    private DeepSeekAPI deepSeekAPI;
    private List<Message> chatHistory;
    private JScrollPane scrollPane;

    // 图标
    private ImageIcon userIcon;
    private ImageIcon aiIcon;

    public ChatClient(String apiKey) {
        this.deepSeekAPI = new DeepSeekAPI(apiKey);
        this.chatHistory = new ArrayList<>();

        // 加载图标
        try {
            // 创建默认图标
            userIcon = createDefaultIcon(new Color(66, 133, 244), "你");
            aiIcon = createDefaultIcon(new Color(52, 168, 83), "AI");

        } catch (Exception e) {
            // 如果图标加载失败，使用默认图标
            System.out.println("创建默认图标: " + e.getMessage());
            userIcon = createDefaultIcon(Color.BLUE, "U");
            aiIcon = createDefaultIcon(Color.GREEN, "AI");
        }

        initializeUI();
    }

    private ImageIcon createDefaultIcon(Color color, String text) {
        int size = 40;
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();

        // 启用抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 绘制圆形背景
        g2d.setColor(color);
        g2d.fillOval(2, 2, size-4, size-4);

        // 绘制白色边框
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval(2, 2, size-4, size-4);

        // 绘制文字
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        int textHeight = fm.getAscent();
        g2d.drawString(text, (size - textWidth) / 2, (size + textHeight) / 2 - 4);

        g2d.dispose();
        return new ImageIcon(image);
    }

    private void initializeUI() {
        setTitle("DeepSeek Chat Client - 谷子");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(new Color(245, 245, 245));

        // 顶部标题
        JLabel titleLabel = new JLabel("DeepSeek 聊天助手", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 20));
        titleLabel.setForeground(new Color(66, 133, 244));
        titleLabel.setBorder(new EmptyBorder(0, 0, 10, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 消息列表
        messageModel = new DefaultListModel<>();
        messageList = new JList<>(messageModel);
        messageList.setCellRenderer(new MessageCellRenderer());
        messageList.setBackground(new Color(250, 250, 250));
        messageList.setFixedCellHeight(-1); // 自动高度

        scrollPane = new JScrollPane(messageList);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                "聊天记录"
        ));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // 输入面板
        JPanel inputPanel = new JPanel(new BorderLayout(10, 10));
        inputPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        inputPanel.setBackground(new Color(245, 245, 245));

        inputField = new JTextField();
        inputField.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        inputField.addActionListener(e -> sendMessage());

        sendButton = new JButton("发送 (Enter)");
        sendButton.setFont(new Font("Microsoft YaHei", Font.BOLD, 14));
        sendButton.addActionListener(e -> sendMessage());
        sendButton.setBackground(new Color(66, 133, 244));
        sendButton.setForeground(Color.WHITE);
        sendButton.setFocusPainted(false);
        sendButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        sendButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        mainPanel.add(inputPanel, BorderLayout.SOUTH);

        // 控制面板
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controlPanel.setBackground(new Color(245, 245, 245));

        JButton clearButton = new JButton("清空聊天");
        clearButton.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        clearButton.addActionListener(e -> clearChat());
        clearButton.setBackground(new Color(255, 255, 255));
        clearButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));

        JButton settingsButton = new JButton("设置API Key");
        settingsButton.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        settingsButton.addActionListener(e -> showSettingsDialog());
        settingsButton.setBackground(new Color(255, 255, 255));
        settingsButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));

        controlPanel.add(clearButton);
        controlPanel.add(settingsButton);

        // 状态标签
        JLabel statusLabel = new JLabel("就绪");
        statusLabel.setFont(new Font("Microsoft YaHei", Font.ITALIC, 12));
        statusLabel.setForeground(Color.GRAY);
        controlPanel.add(Box.createHorizontalGlue());
        controlPanel.add(statusLabel);

        mainPanel.add(controlPanel, BorderLayout.NORTH);

        add(mainPanel);

        // 添加欢迎消息
        addMessage(new Message("元宝", "你好！我是DeepSeek AI助手，有什么可以帮你的吗？", false));

        // 设置窗口关闭事件
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveChatHistory();
            }
        });

        // 设置窗口图标
        try {
            setIconImage(Toolkit.getDefaultToolkit().createImage("icon.png"));
        } catch (Exception e) {
            // 忽略图标加载失败
        }
    }

    private void sendMessage() {
        String messageText = inputField.getText().trim();
        if (messageText.isEmpty()) {
            return;
        }

        // 添加用户消息
        Message userMessage = new Message("你", messageText, true);
        addMessage(userMessage);
        chatHistory.add(userMessage);

        // 清空输入框
        inputField.setText("");

        // 禁用发送按钮
        sendButton.setEnabled(false);
        sendButton.setText("思考中...");

        // 滚动到底部
        SwingUtilities.invokeLater(() -> {
            int lastIndex = messageModel.getSize() - 1;
            if (lastIndex >= 0) {
                messageList.ensureIndexIsVisible(lastIndex);
            }
        });

        // 在新线程中调用API
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return deepSeekAPI.sendMessage(messageText);
            }

            @Override
            protected void done() {
                try {
                    String response = get();
                    Message aiMessage = new Message("谷子", response, false);
                    addMessage(aiMessage);
                    chatHistory.add(aiMessage);

                    // 自动滚动到底部
                    SwingUtilities.invokeLater(() -> {
                        int lastIndex = messageModel.getSize() - 1;
                        if (lastIndex >= 0) {
                            messageList.ensureIndexIsVisible(lastIndex);
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(ChatClient.this,
                            "发送失败: " + e.getMessage(),
                            "错误",
                            JOptionPane.ERROR_MESSAGE);

                    addMessage(new Message("系统", "消息发送失败: " + e.getMessage(), false));
                } finally {
                    // 重新启用发送按钮
                    sendButton.setEnabled(true);
                    sendButton.setText("发送 (Enter)");
                }
            }
        }.execute();
    }

    private void addMessage(Message message) {
        messageModel.addElement(message);
    }

    private void clearChat() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要清空所有聊天记录吗？",
                "确认清空",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            messageModel.clear();
            chatHistory.clear();

            // 添加欢迎消息
            addMessage(new Message("谷子", "聊天记录已清空！有什么可以帮助你的吗？", false));
        }
    }

    private void showSettingsDialog() {
        String apiKey = JOptionPane.showInputDialog(this,
                "请输入DeepSeek API Key:",
                deepSeekAPI.getApiKey() != null && !deepSeekAPI.getApiKey().isEmpty() ?
                        "已设置（点击确定不更改）" : "");

        if (apiKey != null && !apiKey.trim().isEmpty() && !apiKey.equals("已设置（点击确定不更改）")) {
            deepSeekAPI.setApiKey(apiKey.trim());
            JOptionPane.showMessageDialog(this,
                    "API Key已更新！",
                    "成功",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void saveChatHistory() {
        try {
            // 保存聊天记录到文件
            FileWriter writer = new FileWriter("chat_history.txt", true);
            writer.write("=== 聊天记录保存于 " + java.time.LocalDateTime.now() + " ===\n");
            for (Message msg : chatHistory) {
                writer.write("[" + msg.getFormattedTime() + "] " + msg.getSender() + ": " +
                        msg.getContent() + "\n");
            }
            writer.write("\n");
            writer.close();
            System.out.println("聊天记录已保存到 chat_history.txt");
        } catch (IOException e) {
            System.out.println("保存聊天记录失败: " + e.getMessage());
        }
    }

    // 自定义消息渲染器
    private class MessageCellRenderer extends JPanel implements ListCellRenderer<Message> {
        private JLabel iconLabel;
        private JTextArea messageArea;
        private JLabel timeLabel;
        private JPanel bubblePanel;

        public MessageCellRenderer() {
            setLayout(new BorderLayout(10, 5));
            setOpaque(true);
            setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

            // 图标标签
            iconLabel = new JLabel();
            iconLabel.setPreferredSize(new Dimension(40, 40));

            // 消息气泡面板
            bubblePanel = new JPanel();
            bubblePanel.setLayout(new BorderLayout(5, 5));
            bubblePanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
            bubblePanel.setMaximumSize(new Dimension(600, Integer.MAX_VALUE));

            // 消息内容区域
            messageArea = new JTextArea();
            messageArea.setLineWrap(true);
            messageArea.setWrapStyleWord(true);
            messageArea.setEditable(false);
            messageArea.setOpaque(false);
            messageArea.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
            messageArea.setMargin(new Insets(0, 0, 0, 0));

            // 时间标签
            timeLabel = new JLabel();
            timeLabel.setFont(new Font("Microsoft YaHei", Font.ITALIC, 10));
            timeLabel.setForeground(new Color(100, 100, 100));
            timeLabel.setHorizontalAlignment(SwingConstants.RIGHT);

            JPanel contentPanel = new JPanel(new BorderLayout());
            contentPanel.add(messageArea, BorderLayout.CENTER);
            contentPanel.add(timeLabel, BorderLayout.SOUTH);
            contentPanel.setOpaque(false);

            bubblePanel.add(contentPanel, BorderLayout.CENTER);

            add(iconLabel, BorderLayout.WEST);
            add(bubblePanel, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Message> list,
                                                      Message message, int index, boolean isSelected, boolean cellHasFocus) {

            // 设置图标
            iconLabel.setIcon(message.isUser() ? userIcon : aiIcon);

            // 设置消息内容
            messageArea.setText(message.getContent());

            // 设置时间
            timeLabel.setText(message.getFormattedTime());

            // 计算消息区域最佳大小
            FontMetrics metrics = messageArea.getFontMetrics(messageArea.getFont());
            int textWidth = metrics.stringWidth(message.getContent());
            int lineCount = (int) Math.ceil((double) textWidth / 500.0);
            int lineHeight = metrics.getHeight();
            int textHeight = lineCount * lineHeight;

            messageArea.setPreferredSize(new Dimension(500, Math.max(40, textHeight + 20)));

            // 设置气泡颜色和位置
            if (message.isUser()) {
                // 用户消息在右侧
                removeAll();
                add(bubblePanel, BorderLayout.EAST);
                add(iconLabel, BorderLayout.WEST);
                bubblePanel.setBackground(new Color(220, 240, 255)); // 浅蓝色
            } else {
                // AI消息在左侧
                removeAll();
                add(iconLabel, BorderLayout.WEST);
                add(bubblePanel, BorderLayout.CENTER);
                bubblePanel.setBackground(new Color(240, 255, 240)); // 浅绿色
            }

            // 设置边框
            int radius = 15;
            bubblePanel.setBorder(new RoundedBorder(radius,
                    message.isUser() ? new Color(180, 220, 255) : new Color(180, 240, 200)));

            setBackground(list.getBackground());
            setOpaque(true);

            return this;
        }
    }

    // 修复的圆角边框类
    private static class RoundedBorder implements Border {
        private int radius;
        private Color borderColor;

        public RoundedBorder(int radius, Color borderColor) {
            this.radius = radius;
            this.borderColor = borderColor;
        }

        public Insets getBorderInsets(Component c) {
            return new Insets(this.radius + 1, this.radius + 1, this.radius + 1, this.radius + 1);
        }

        public boolean isBorderOpaque() {
            return true;
        }

        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(borderColor);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }
    }
}