package com.voiceapi;

/**
 * Represents a request to the YourVoic text-to-speech API.
 */
public class VoiceRequest {

    private String text;
    private String voice;
    private String language;

    public VoiceRequest(String text, String voice, String language) {
        this.text = text;
        this.voice = voice;
        this.language = language;
    }

    // Getters and Setters

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getVoice() {
        return voice;
    }

    public void setVoice(String voice) {
        this.voice = voice;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    @Override
    public String toString() {
        return "VoiceRequest{" +
                "text='" + text + '\'' +
                ", voice='" + voice + '\'' +
                ", language='" + language + '\'' +
                '}';
    }
}
