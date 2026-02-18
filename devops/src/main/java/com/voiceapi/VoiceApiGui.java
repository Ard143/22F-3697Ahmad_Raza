package com.voiceapi;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.asynchttpclient.AsyncHttpClient;
import org.asynchttpclient.DefaultAsyncHttpClient;
import org.asynchttpclient.Response;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * GUI Application for YourVoic Text-to-Speech API.
 * Users enter text, select a voice and language, then generate and download audio.
 */
public class VoiceApiGui extends JFrame {

    // ── UI Colors (Dark Theme) ──
    private static final Color BG_DARK      = new Color(24, 24, 32);
    private static final Color BG_PANEL     = new Color(32, 32, 48);
    private static final Color BG_INPUT     = new Color(44, 44, 64);
    private static final Color ACCENT       = new Color(99, 102, 241);   // indigo
    private static final Color ACCENT_HOVER = new Color(129, 132, 255);
    private static final Color TEXT_PRIMARY  = new Color(230, 230, 245);
    private static final Color TEXT_SECONDARY= new Color(160, 160, 185);
    private static final Color SUCCESS      = new Color(34, 197, 94);
    private static final Color ERROR_COLOR  = new Color(239, 68, 68);

    // ── API ──
    private static final String API_URL = "https://yourvoic.com/api/generate";

    // ── Voices & Languages ──
    private static final String[] VOICES    = {"Zephyr", "Aria", "Nova", "Onyx", "Shimmer", "Echo", "Fable", "Alloy"};
    private static final String[][] LANGUAGES = {
        {"English (US)",  "en-US"},
        {"English (UK)",  "en-GB"},
        {"French",        "fr-FR"},
        {"German",        "de-DE"},
        {"Spanish",       "es-ES"},
        {"Italian",       "it-IT"},
        {"Portuguese",    "pt-BR"},
        {"Japanese",      "ja-JP"},
        {"Chinese",       "zh-CN"},
        {"Korean",        "ko-KR"},
        {"Arabic",        "ar-XA"},
        {"Hindi",         "hi-IN"},
    };

    // ── Components ──
    private JTextArea   textArea;
    private JComboBox<String> voiceCombo;
    private JComboBox<String> langCombo;
    private JButton     generateBtn;
    private JLabel      statusLabel;
    private JProgressBar progressBar;

    public VoiceApiGui() {
        setTitle("YourVoic — Text to Speech");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(620, 560);
        setMinimumSize(new Dimension(500, 480));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout());

        add(buildHeader(),  BorderLayout.NORTH);
        add(buildCenter(),  BorderLayout.CENTER);
        add(buildFooter(),  BorderLayout.SOUTH);
    }

    // ═══════════════════════════════════════════════════
    //  Header
    // ═══════════════════════════════════════════════════
    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setBackground(BG_PANEL);
        header.setBorder(new EmptyBorder(18, 24, 14, 24));
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("🎙  YourVoic Text-to-Speech");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Enter text below, pick a voice, and generate audio.");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        return header;
    }

    // ═══════════════════════════════════════════════════
    //  Center — text area + options
    // ═══════════════════════════════════════════════════
    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setBackground(BG_DARK);
        center.setBorder(new EmptyBorder(16, 24, 8, 24));

        // Text area
        textArea = new JTextArea(8, 40);
        textArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        textArea.setBackground(BG_INPUT);
        textArea.setForeground(TEXT_PRIMARY);
        textArea.setCaretColor(ACCENT);
        textArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 90), 1, true),
            new EmptyBorder(10, 12, 10, 12)
        ));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setText("Hello! This is a sample text for speech generation.");

        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BG_INPUT);

        // Options row
        JPanel optionsRow = new JPanel(new GridBagLayout());
        optionsRow.setBackground(BG_DARK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 0, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Voice
        gbc.gridx = 0; gbc.weightx = 0;
        optionsRow.add(styledLabel("Voice"), gbc);

        voiceCombo = styledCombo(VOICES);
        gbc.gridx = 1; gbc.weightx = 0.4;
        optionsRow.add(voiceCombo, gbc);

        // Language
        String[] langNames = new String[LANGUAGES.length];
        for (int i = 0; i < LANGUAGES.length; i++) langNames[i] = LANGUAGES[i][0];

        gbc.gridx = 2; gbc.weightx = 0;
        optionsRow.add(styledLabel("Language"), gbc);

        langCombo = styledCombo(langNames);
        gbc.gridx = 3; gbc.weightx = 0.4;
        optionsRow.add(langCombo, gbc);

        // Generate button
        generateBtn = new JButton("🔊  Generate & Download");
        generateBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        generateBtn.setBackground(ACCENT);
        generateBtn.setForeground(Color.WHITE);
        generateBtn.setFocusPainted(false);
        generateBtn.setBorderPainted(false);
        generateBtn.setOpaque(true);
        generateBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        generateBtn.setPreferredSize(new Dimension(0, 42));
        generateBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { generateBtn.setBackground(ACCENT_HOVER); }
            public void mouseExited(java.awt.event.MouseEvent e)  { generateBtn.setBackground(ACCENT); }
        });
        generateBtn.addActionListener(this::onGenerate);

        gbc.gridx = 4; gbc.weightx = 0.2;
        gbc.insets = new Insets(0, 0, 0, 0);
        optionsRow.add(generateBtn, gbc);

        center.add(scroll, BorderLayout.CENTER);
        center.add(optionsRow, BorderLayout.SOUTH);
        return center;
    }

    // ═══════════════════════════════════════════════════
    //  Footer — status + progress
    // ═══════════════════════════════════════════════════
    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout(8, 0));
        footer.setBackground(BG_PANEL);
        footer.setBorder(new EmptyBorder(10, 24, 14, 24));

        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLabel.setForeground(TEXT_SECONDARY);

        progressBar = new JProgressBar();
        progressBar.setIndeterminate(false);
        progressBar.setPreferredSize(new Dimension(0, 6));
        progressBar.setBackground(BG_INPUT);
        progressBar.setForeground(ACCENT);
        progressBar.setBorderPainted(false);
        progressBar.setVisible(false);

        footer.add(statusLabel, BorderLayout.CENTER);
        footer.add(progressBar, BorderLayout.SOUTH);
        return footer;
    }

    // ═══════════════════════════════════════════════════
    //  Generate action
    // ═══════════════════════════════════════════════════
    private void onGenerate(ActionEvent e) {
        String text = textArea.getText().trim();
        if (text.isEmpty()) {
            setStatus("⚠  Please enter some text first.", ERROR_COLOR);
            return;
        }

        String voice    = VOICES[voiceCombo.getSelectedIndex()];
        String langCode = LANGUAGES[langCombo.getSelectedIndex()][1];

        // Disable UI while processing
        generateBtn.setEnabled(false);
        generateBtn.setText("⏳  Generating...");
        progressBar.setIndeterminate(true);
        progressBar.setVisible(true);
        setStatus("Sending request to API...", TEXT_SECONDARY);

        // Run API call in background thread
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                // Build JSON body
                String jsonBody = String.format(
                    "{\"text\":\"%s\",\"voice\":\"%s\",\"language\":\"%s\"}",
                    escapeJson(text), voice, langCode
                );

                AsyncHttpClient client = new DefaultAsyncHttpClient();
                try {
                    Response response = client.prepare("POST", API_URL)
                        .setHeader("Content-Type", "application/json")
                        .setBody(jsonBody)
                        .execute()
                        .toCompletableFuture()
                        .join();

                    if (response.getStatusCode() != 200) {
                        throw new RuntimeException("API error: " + response.getStatusCode()
                            + " — " + response.getResponseBody());
                    }

                    // Parse JSON response
                    JsonObject json = JsonParser.parseString(response.getResponseBody()).getAsJsonObject();
                    if (!json.has("audio_url") || !json.get("success").getAsBoolean()) {
                        throw new RuntimeException("API returned failure: " + response.getResponseBody());
                    }

                    return json.get("audio_url").getAsString();
                } finally {
                    client.close();
                }
            }

            @Override
            protected void done() {
                try {
                    String audioUrl = get();
                    SwingUtilities.invokeLater(() -> {
                        setStatus("✅  Audio generated! Choose where to save...", SUCCESS);
                        promptAndDownload(audioUrl);
                    });
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        setStatus("❌  " + ex.getCause().getMessage(), ERROR_COLOR);
                        resetButton();
                    });
                }
            }
        }.execute();
    }

    // ═══════════════════════════════════════════════════
    //  Download audio file
    // ═══════════════════════════════════════════════════
    private void promptAndDownload(String audioUrl) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Audio File");
        chooser.setSelectedFile(new File("generated_audio.mp3"));
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("MP3 Audio", "mp3"));

        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            setStatus("Download cancelled.", TEXT_SECONDARY);
            resetButton();
            return;
        }

        File targetFile = chooser.getSelectedFile();
        if (!targetFile.getName().endsWith(".mp3")) {
            targetFile = new File(targetFile.getAbsolutePath() + ".mp3");
        }

        setStatus("⬇  Downloading audio...", ACCENT);
        File finalTarget = targetFile;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try (InputStream in = new URL(audioUrl).openStream()) {
                    Files.copy(in, finalTarget.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    long sizeKB = finalTarget.length() / 1024;
                    SwingUtilities.invokeLater(() -> {
                        setStatus("✅  Saved to " + finalTarget.getName() + " (" + sizeKB + " KB)", SUCCESS);
                        resetButton();
                    });
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        setStatus("❌  Download failed: " + ex.getMessage(), ERROR_COLOR);
                        resetButton();
                    });
                }
            }
        }.execute();
    }

    // ═══════════════════════════════════════════════════
    //  Helpers
    // ═══════════════════════════════════════════════════
    private void setStatus(String msg, Color color) {
        statusLabel.setText(msg);
        statusLabel.setForeground(color);
    }

    private void resetButton() {
        generateBtn.setEnabled(true);
        generateBtn.setText("🔊  Generate & Download");
        progressBar.setIndeterminate(false);
        progressBar.setVisible(false);
    }

    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private JLabel styledLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(TEXT_SECONDARY);
        return lbl;
    }

    private JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        combo.setBackground(BG_INPUT);
        combo.setForeground(TEXT_PRIMARY);
        combo.setPreferredSize(new Dimension(140, 34));
        return combo;
    }

    // ═══════════════════════════════════════════════════
    //  Main
    // ═══════════════════════════════════════════════════
    public static void main(String[] args) {
        // Use system look-and-feel for file chooser, dark theme for the rest
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            VoiceApiGui gui = new VoiceApiGui();
            gui.setVisible(true);
        });
    }
}
