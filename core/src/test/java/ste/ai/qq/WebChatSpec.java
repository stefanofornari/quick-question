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

import java.net.URL;
import java.util.concurrent.atomic.AtomicReference;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

public class WebChatSpec extends ApplicationTest {

    private Stage stage;
    private WebChat chat;

    private AtomicReference<URL> providerURL = new AtomicReference();

    @Override
    public void start(final Stage stage) throws Exception {

        this.stage = stage;

        this.chat = new WebChat(new WebChatService() {
            @Override
            public void navigateTo(final URL url) {
                providerURL.set(url);
            }
        });

        Scene scene = new Scene(new StackPane(chat), 768, 1024);
        stage.setScene(scene);
        stage.show();
    }

    @Test
    void show_ChatGPT_start_startup() {
        WaitForAsyncUtils.waitForFxEvents();
        then(providerURL.get().toExternalForm()).isEqualTo(Provider.CHATGPT.url);
    }

    @Test
    void constructor_sanity_check() {
        thenThrownBy(() -> {
            new WebChat(null);
        }).isInstanceOf(IllegalArgumentException.class).hasMessage("service cannot be null");
    }

    @Test
    void showProvider_sanity_check() {
        thenThrownBy(() -> {
            chat.showProvider(null);
        }).isInstanceOf(IllegalArgumentException.class).hasMessage("provider cannot be null");
    }
}
