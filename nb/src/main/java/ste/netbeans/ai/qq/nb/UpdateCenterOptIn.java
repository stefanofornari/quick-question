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
import java.net.URI;
import java.net.URL;
import java.util.Arrays;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import org.netbeans.api.autoupdate.UpdateUnitProvider;
import org.netbeans.api.autoupdate.UpdateUnitProviderFactory;
import org.netbeans.api.progress.ProgressHandle;
import org.openide.DialogDisplayer;
import org.openide.NotifyDescriptor;
import org.openide.modules.ModuleInfo;
import org.openide.modules.Modules;
import org.openide.util.NbPreferences;
import org.openide.util.RequestProcessor;
import org.openide.windows.OnShowing;

/**
 * Asks the user at IDE startup whether to add Ste's plugin update center.
 * <p>
 * <b>This class is shared by all of Ste's plugins: apart from the package, keep
 * it identical in all of them.</b> They coexist because they use the same
 * provider code name and the same preferences node:
 * <ul>
 * <li>there is only one update center, enabled or disabled for all plugins in
 * Tools &rarr; Plugins &rarr; Settings;</li>
 * <li>once the update center is registered nobody asks again;</li>
 * <li>a "No" holds for all plugins; only a new version of a plugin that has
 * already seen it asks again.</li>
 * </ul>
 */
@OnShowing
public final class UpdateCenterOptIn implements Runnable {

    private static final Logger LOG = Logger.getLogger(UpdateCenterOptIn.class.getName());

    // Shared by all plugins: do not change in one plugin only
    static final String PROVIDER_CODE_NAME = "ste.nb.plugins";
    static final String PROVIDER_DISPLAY_NAME = "Ste Plugin Repository";
    static final String CATALOG_URL = "https://nb-ste-plugins.stefanofornari.workers.dev/registry";
    static final String PREFERENCES_NODE = "ste/nb/plugins";
    static final String PREF_ACCEPTED = "update_center_accepted";
    static final String PREF_ASKED = "update_center_asked.";
    /** avoids two plugins asking in the same IDE session */
    static final String SESSION_ASKED = "ste.nb.plugins.update_center_asked";

    private static final RequestProcessor RP = new RequestProcessor(UpdateCenterOptIn.class);

    private final String plugin;
    private final String version;
    private final Predicate<String> confirm;

    /**
     * Constructor used by NetBeans.
     */
    public UpdateCenterOptIn() {
        final ModuleInfo module = Modules.getDefault().ownerOf(UpdateCenterOptIn.class);

        plugin = module.getCodeNameBase();
        version = String.valueOf(module.getSpecificationVersion());
        confirm = question -> askUser(module.getDisplayName() + " v" + version, question);
    }

    /**
     * @param plugin code name of the plugin asking
     * @param version its version
     * @param confirm shows the given question and returns true if accepted
     */
    UpdateCenterOptIn(final String plugin, final String version, final Predicate<String> confirm) {
        this.plugin = plugin;
        this.version = version;
        this.confirm = confirm;
    }

    @Override
    public void run() {
        final Preferences preferences = preferences();
        final UpdateUnitProvider existing = updateCenter();

        if (existing != null) {
            migrateUrlIfNeeded(existing);
            preferences.putBoolean(PREF_ACCEPTED, true);
            return;
        }
        if (preferences.getBoolean(PREF_ACCEPTED, false)) {
            return;  // accepted in the past and then removed by the user
        }

        final String askedVersion = preferences.get(PREF_ASKED + plugin, null);
        if (version.equals(askedVersion)) {
            return;
        }
        final boolean answeredElsewhere = (askedVersion == null) && askedByAnyPlugin(preferences);
        preferences.put(PREF_ASKED + plugin, version);
        if (answeredElsewhere || (System.getProperty(SESSION_ASKED) != null)) {
            return;
        }
        System.setProperty(SESSION_ASKED, plugin);

        final boolean accepted = confirm.test(
            "Add the " + PROVIDER_DISPLAY_NAME + " update center?\n\n"
            + "It lets NetBeans install and update this and other plugins from\n"
            + CATALOG_URL + "\n\n"
            + "You can enable, disable or remove it at any time in\n"
            + "Tools > Plugins > Settings."
        );
        if (accepted) {
            setUpdateCenterEnabled(true);
        }
    }

    /**
     * Enables or disables the update center for all plugins, registering it
     * first if needed.
     *
     * @param enable true to enable, false to disable
     */
    public static void setUpdateCenterEnabled(final boolean enable) {
        final UpdateUnitProvider existing = updateCenter();

        if (existing != null) {
            migrateUrlIfNeeded(existing);
            existing.setEnable(enable);
        } else if (enable) {
            register();
        }
        if (enable) {
            preferences().putBoolean(PREF_ACCEPTED, true);
        }
    }

    // --------------------------------------------------------- private methods

    private static void migrateUrlIfNeeded(final UpdateUnitProvider provider) {
        if (!CATALOG_URL.equals(String.valueOf(provider.getProviderURL()))) {
            provider.setProviderURL(catalogUrl());
        }
    }

    private static Preferences preferences() {
        return NbPreferences.root().node(PREFERENCES_NODE);
    }

    private static boolean askedByAnyPlugin(final Preferences preferences) {
        try {
            return Arrays.stream(preferences.keys()).anyMatch(key -> key.startsWith(PREF_ASKED));
        } catch (BackingStoreException x) {
            LOG.log(Level.WARNING, "Could not read preferences", x);
            return false;
        }
    }

    /** The registered update center, matched by code name or URL, or null */
    private static UpdateUnitProvider updateCenter() {
        return UpdateUnitProviderFactory.getDefault().getUpdateUnitProviders(false).stream()
            .filter(provider -> PROVIDER_CODE_NAME.equals(provider.getName())
                || CATALOG_URL.equals(String.valueOf(provider.getProviderURL())))
            .findFirst()
            .orElse(null);
    }

    /** Registers the update center and refreshes its catalog off the EDT */
    private static void register() {
        final UpdateUnitProvider provider = UpdateUnitProviderFactory.getDefault()
            .create(PROVIDER_CODE_NAME, PROVIDER_DISPLAY_NAME, catalogUrl());
        provider.setEnable(true);

        RP.post(() -> {
            final ProgressHandle handle =
                ProgressHandle.createHandle("Refreshing " + PROVIDER_DISPLAY_NAME + "...");
            handle.start();
            try {
                provider.refresh(handle, true);
            } catch (IOException x) {
                LOG.log(Level.WARNING, "Failed to refresh " + CATALOG_URL, x);
            } finally {
                handle.finish();
            }
        });
    }

    private static URL catalogUrl() {
        try {
            return URI.create(CATALOG_URL).toURL();
        } catch (IOException x) {
            throw new IllegalStateException(x);
        }
    }

    private static boolean askUser(final String title, final String question) {
        final NotifyDescriptor dialog = new NotifyDescriptor.Confirmation(
            question, title, NotifyDescriptor.YES_NO_OPTION, NotifyDescriptor.QUESTION_MESSAGE
        );

        return NotifyDescriptor.YES_OPTION.equals(DialogDisplayer.getDefault().notify(dialog));
    }
}