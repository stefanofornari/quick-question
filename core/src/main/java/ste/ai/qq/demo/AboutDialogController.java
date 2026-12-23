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
import javafx.fxml.FXML;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;

public class AboutDialogController {

    private final Logger log = Logger.getLogger(getClass().getName());

    VBox root;
    @FXML private Button closeButton;
    private Runnable onClose;

    @FXML
    private void initialize() {
        log.finest(() -> "initializing the controller");

        closeButton.setOnAction(e -> {
            if (onClose != null) {
                onClose.run();
            }
        });
    }

    void setOnClose(Runnable onClose) {
        this.onClose = onClose;
    }
}
