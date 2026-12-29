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

package ste.netbeans.ai.qq.nb;

import java.io.IOException;
import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.scene.image.Image;
import org.openide.windows.OnShowing;
import ste.netbeans.javafx.UpdateCenterOptIn;

/**
 * Asks the user at IDE startup whether to add Ste's plugin update center.
 */
@OnShowing
public class UpdateCenterSetup implements Runnable {

    private static final Logger LOG = Logger.getLogger(UpdateCenterSetup.class.getName());

    static final String CATALOG_URL =
        "https://nb-ste-plugins.stefanofornari.workers.dev/updates";
    static final String PROVIDER_DISPLAY_NAME = "Ste Plugin Repository";
    static final String LOGO_PATH = "/ste/ai/qq/logo-qq-128x128.png";

    @Override
    public void run() {
        new UpdateCenterOptIn(CATALOG_URL, PROVIDER_DISPLAY_NAME, logo(LOGO_PATH))
            .ask(UpdateCenterSetup.class);
    }

    /**
     * Loads the logo shown in the opt-in dialog.
     *
     * @param path classpath resource of the image
     *
     * @return the image, or null if it cannot be loaded (the dialog is then
     * shown without it)
     */
    static Image logo(final String path) {
        try (InputStream is = UpdateCenterSetup.class.getResourceAsStream(path)) {
            if (is == null) {
                LOG.warning(() -> "Update center logo not found: " + path);
                return null;
            }
            final Image image = new Image(is);
            return image.isError() ? null : image;
        } catch (IOException | RuntimeException x) {
            LOG.log(Level.WARNING, "Could not load update center logo " + path, x);
            return null;
        }
    }
}
