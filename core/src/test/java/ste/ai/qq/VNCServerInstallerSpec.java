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

import ste.ai.qq.VNCServerInstaller;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ste.xtest.logging.ListLogHandler;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

class VNCServerInstallerSpec {

    @Test
    void vnc_server_binaries_already_installed_and_up_to_date_does_not_modify_installation(@TempDir final Path tempDir) throws Exception {
        final Path sourceJar = Path.of(VNCServerInstallerSpec.class.getClassLoader()
            .getResource("tigervnc-1.16.2.x86_64.jar").toURI());
        final Path destination = tempDir.resolve("quickquestion");
        final Path installDir = destination.resolve("tigervnc-1.16.2.x86_64");
        Files.createDirectories(installDir);

        final Logger logger = Logger.getLogger(VNCServerInstaller.class.getName());
        final ListLogHandler handler = new ListLogHandler();
        logger.addHandler(handler);

        try {
            new VNCServerInstaller(sourceJar).installInto(destination);

            then(installDir).exists().isDirectory();
            ste.xtest.logging.LogAssertions.then(handler.getRecords())
                .containsINFO("VNC server binaries already installed and up-to-date at {0}");
        } finally {
            logger.removeHandler(handler);
        }
    }

    @Test
    void vnc_server_binaries_missing_installs_them(@TempDir final Path tempDir) throws Exception {
        final Path sourceJar = Path.of(VNCServerInstallerSpec.class.getClassLoader()
            .getResource("tigervnc-1.16.2.x86_64.jar").toURI());
        final Path destination = tempDir.resolve("quickquestion");

        final Logger logger = Logger.getLogger(VNCServerInstaller.class.getName());
        final ListLogHandler handler = new ListLogHandler();
        logger.addHandler(handler);

        try {
            new VNCServerInstaller(sourceJar).installInto(destination);

            final Path installDir = destination.resolve("tigervnc-1.16.2.x86_64");
            final Path vncBin = installDir.resolve("usr").resolve("bin").resolve("Xvnc");
            then(installDir).exists().isDirectory();
            then(vncBin).exists().isRegularFile();
            ste.xtest.logging.LogAssertions.then(handler.getRecords())
                .containsINFO("VNC server binaries installed at {0}");
        } finally {
            logger.removeHandler(handler);
        }
    }

    @Test
    void vnc_server_binaries_outdated_updates_them(@TempDir final Path tempDir) throws Exception {
        final Path sourceJar = Path.of(VNCServerInstallerSpec.class.getClassLoader()
            .getResource("tigervnc-1.16.2.x86_64.jar").toURI());
        final Path destination = tempDir.resolve("quickquestion");
        final Path oldInstallDir = destination.resolve("tigervnc-1.16.1.x86_64");
        Files.createDirectories(oldInstallDir);

        final Logger logger = Logger.getLogger(VNCServerInstaller.class.getName());
        final ListLogHandler handler = new ListLogHandler();
        logger.addHandler(handler);

        try {
            new VNCServerInstaller(sourceJar).installInto(destination);

            final Path newInstallDir = destination.resolve("tigervnc-1.16.2.x86_64");
            final Path vncBin = newInstallDir.resolve("usr").resolve("bin").resolve("Xvnc");
            then(newInstallDir).exists().isDirectory();
            then(vncBin).exists().isRegularFile();
            ste.xtest.logging.LogAssertions.then(handler.getRecords())
                .containsINFO("VNC server binaries installed at {0}");
        } finally {
            logger.removeHandler(handler);
        }
    }

    @Test
    void vnc_server_package_not_found_raises_error(@TempDir final Path tempDir) {
        final Path missingJar = tempDir.resolve("missing").resolve("tiger-vnc-mini-1.16.2.jar");
        final Path destination = tempDir.resolve("quickquestion");

        thenThrownBy(() -> new VNCServerInstaller(missingJar).installInto(destination))
            .isInstanceOf(java.io.IOException.class);
    }
}
