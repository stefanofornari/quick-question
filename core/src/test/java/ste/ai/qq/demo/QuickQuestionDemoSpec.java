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
package ste.ai.qq.demo;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import static org.assertj.core.api.BDDAssertions.then;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

public class QuickQuestionDemoSpec extends ApplicationTest {

    private Stage stage;
    private QuickQuestionDemoController controller;

    @Override
    public void start(final Stage stage) throws Exception {

        this.stage = stage;

        FXMLLoader loader = new FXMLLoader(getClass().getResource("QuickQuestionDemo.fxml"));
        AnchorPane root = loader.load();
        controller = loader.getController();

        Scene scene = new Scene(root, 768, 1024);
        stage.setScene(scene);
        stage.show();
    }

    @Test
    void basic_ui_elements_are_updated() {
        WaitForAsyncUtils.waitForFxEvents();
        then(controller.titleBar.getTitle()).isEqualTo("QuickQuestion Demo");
    }
}
