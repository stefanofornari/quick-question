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

import java.io.InputStream;
import javafx.scene.image.Image;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.BDDAssertions.then;

class UpdateCenterSetupSpec {

    @Test
    void shared_configuration_is_the_expected_one() {
        then(UpdateCenterSetup.PROVIDER_DISPLAY_NAME).isEqualTo("Ste Plugin Repository");
        then(UpdateCenterSetup.CATALOG_URL)
            .isEqualTo("https://nb-ste-plugins.stefanofornari.workers.dev/updates");
    }

    @Test
    void logo_is_available() throws Exception {
        try (InputStream logo = UpdateCenterSetup.class.getResourceAsStream(UpdateCenterSetup.LOGO_PATH)) {
            then(logo).isNotNull();
        }
    }

    @Test
    void logo_loads_without_starting_javafx() {
        final Image logo = UpdateCenterSetup.logo(UpdateCenterSetup.LOGO_PATH);

        then(logo).isNotNull();
        then(logo.isError()).isFalse();
        then(logo.getWidth()).isEqualTo(128.0);
    }

    @Test
    void missing_logo_gives_no_image() {
        then(UpdateCenterSetup.logo("/not/there.png")).isNull();
    }
}
