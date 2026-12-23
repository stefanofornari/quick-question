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

import java.util.logging.Logger;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import ste.ai.qq.WebChat;
import ste.ai.qq.demo.AboutDialog;
import ste.vnc.viewer.demo.CustomTitleBar;

/**
 *
 */
public class QuickQuestionDemoController {

    private final Logger log = Logger.getLogger(getClass().getName());

    @FXML
    public CustomTitleBar titleBar;

    @FXML
    public WebChat webChat;

    @FXML
    public Region resizeN, resizeS, resizeE, resizeW, resizeNE, resizeNW, resizeSE, resizeSW;

    @FXML
    public void initialize() {
        log.finest(() -> "initializing the controller");

        Platform.runLater(() -> {
            titleBar.onFullscreen(this::onToggleFullScreen);
            titleBar.onAbout(this::onAbout);
            titleBar.onExit(this::onExit);

            titleBar.controller.setupResizeHandlers(
                resizeN, resizeS, resizeE, resizeW,
                resizeNE, resizeNW, resizeSE, resizeSW
            );

            Scene scene = titleBar.getScene();
            if (scene != null) {
                KeyCombination quitShortcut = new KeyCodeCombination(
                    KeyCode.Q, KeyCombination.SHORTCUT_DOWN
                );
                scene.getAccelerators().put(quitShortcut, this::onExit);
            }
        });

        log.finest(() -> "controller initialized");
    }

    @FXML
    private void onCloseWindow() {
        stage().close();
    }

    void onExit() {
        System.exit(0);
    }

    @FXML
    private void onToggleFullScreen() {
        final Stage stage = stage();
        stage.setFullScreen(!stage.isFullScreen());
    }

    @FXML
    private void onAbout() {
        AboutDialog dialog = new AboutDialog();
        dialog.setOnClose(() -> {
            if (dialog.getScene() != null && dialog.getScene().getWindow() != null) {
                dialog.getScene().getWindow().hide();
            }
        });

        final Scene dialogScene = new javafx.scene.Scene(dialog);
        // Make the Scene background transparent so the VBox rounded corners render smoothly
        dialogScene.setFill(javafx.scene.paint.Color.TRANSPARENT);
        dialogScene.getStylesheets().add(getClass().getResource("QuickQuestionDemo.css").toExternalForm());

        javafx.stage.Stage dialogStage = new javafx.stage.Stage();
        dialogStage.initOwner(stage());
        // Use TRANSPARENT style instead of UNDECORATED
        dialogStage.initStyle(javafx.stage.StageStyle.TRANSPARENT);
        dialogStage.setScene(dialogScene);
        dialogStage.show();
    }

    protected Stage stage() {
        if (webChat != null) {
            return (Stage)webChat.getScene().getWindow();
        }

        throw new IllegalStateException("no Stage available!");
    }

}
