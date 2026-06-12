package com.eralink.unionuhfreader.mqtt;

import java.io.Serializable;

public class MqttMsg implements Serializable {
    private String title;
    private String content;
    private String action;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }
}
