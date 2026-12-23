/*
 * Copyright (C) 2026 QuickQuestion contributors
 *
 * This program is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; either version 2 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301,
 * USA.
 */
package ste.ai.qq;

import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.logging.Logger;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

public class WebChat extends StackPane {

    final Logger log = Logger.getLogger(getClass().getName());

    final WebChatService service;

    public WebChat() {
        this(new WebChatService());
    }

    protected WebChat(final WebChatService service) {
        log.finest(() -> "creating a new component");
        if (service == null) {
            throw new IllegalArgumentException("service cannot be null");
        }
        final URL url = getClass().getResource("WebChat.fxml");
        FXMLLoader fxmlLoader = new FXMLLoader(url);
        fxmlLoader.setController(this);
        fxmlLoader.setRoot(this);

        try {
            fxmlLoader.load();
        } catch (IOException exception) {
            throw new RuntimeException("Failed to load " + url, exception);
        }

        this.service = service;

        showProvider(Provider.CHATGPT);

        log.finest(() -> "component created");
    }

    public void showProvider(final Provider provider) {
        if (provider == null) {
            throw new IllegalArgumentException("provider cannot be null");
        }
        try {
            service.navigateTo(URI.create(provider.url).toURL());
        } catch (final Exception e) {
            throw new RuntimeException("Failed to navigate to " + provider.displayName, e);
        }
    }

    @FXML
    private void onSwitch(final ActionEvent action) {
        showProvider(Provider.valueOf(((Node)action.getSource()).getId()));
    }
}
