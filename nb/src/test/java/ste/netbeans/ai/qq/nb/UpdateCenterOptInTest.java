/*
 * Copyright 2026 Stefano Fornari
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package ste.netbeans.ai.qq.nb;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.prefs.Preferences;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.netbeans.api.autoupdate.UpdateUnitProvider;
import org.netbeans.api.autoupdate.UpdateUnitProviderFactory;
import org.openide.util.NbPreferences;

import static org.assertj.core.api.BDDAssertions.then;

class UpdateCenterOptInTest {

    private final List<String> questions = new ArrayList<>();

    @BeforeEach
    void before() throws Exception {
        providers().forEach(UpdateUnitProviderFactory.getDefault()::remove);
        final Preferences autoupdate = NbPreferences.root().node("/org/netbeans/modules/autoupdate");
        for (final String child: autoupdate.childrenNames()) {
            autoupdate.node(child).removeNode();
        }
        NbPreferences.root().node(UpdateCenterOptIn.PREFERENCES_NODE).clear();
        System.clearProperty(UpdateCenterOptIn.SESSION_ASKED);
    }

    @Test
    void shared_configuration_is_the_expected_one() {
        then(UpdateCenterOptIn.PROVIDER_CODE_NAME).isEqualTo("ste.nb.plugins");
        then(UpdateCenterOptIn.PROVIDER_DISPLAY_NAME).isEqualTo("Ste Plugin Repository");
        then(UpdateCenterOptIn.CATALOG_URL).isEqualTo("https://stefanofornari.github.io/nb-ste-plugins/updates.xml");
        then(UpdateCenterOptIn.PREFERENCES_NODE).isEqualTo("ste/nb/plugins");
    }

    @Test
    void nothing_is_registered_without_consent() {
        start("one", "1.0", false);

        then(providers()).isEmpty();
        then(questions.get(0)).contains("Tools > Plugins > Settings").contains(UpdateCenterOptIn.CATALOG_URL);
    }

    @Test
    void accepting_registers_one_enabled_update_center_for_all_plugins() {
        start("one", "1.0", true);
        nextSession();
        start("two", "1.0", true);
        start("one", "1.1", true);

        then(questions).hasSize(1);
        then(providers()).hasSize(1).allMatch(UpdateUnitProvider::isEnabled);
    }

    @Test
    void declining_holds_for_all_plugins() {
        start("one", "1.0", false);
        start("two", "1.0", true);
        nextSession();
        start("one", "1.0", true);
        start("two", "1.0", true);

        then(questions).hasSize(1);
        then(providers()).isEmpty();
    }

    @Test
    void new_version_asks_again_after_a_no() {
        start("one", "1.0", false);
        start("two", "1.0", false);
        nextSession();
        start("two", "1.1", false);

        then(questions).hasSize(2);
    }

    @Test
    void two_upgraded_plugins_ask_only_once_per_session() {
        start("one", "1.0", false);
        start("two", "1.0", false);
        nextSession();
        start("one", "1.1", false);
        start("two", "1.1", false);

        then(questions).hasSize(2);
    }

    @Test
    void disabling_holds_for_all_plugins() {
        start("one", "1.0", true);
        UpdateCenterOptIn.setUpdateCenterEnabled(false);
        nextSession();
        start("two", "1.0", true);
        start("one", "1.1", true);

        then(questions).hasSize(1);
        then(providers()).hasSize(1).allMatch(p -> !p.isEnabled());
    }

    @Test
    void removing_holds_for_all_plugins() {
        start("one", "1.0", true);
        providers().forEach(UpdateUnitProviderFactory.getDefault()::remove);
        nextSession();
        start("two", "1.0", true);
        start("one", "1.1", true);

        then(questions).hasSize(1);
        then(providers()).isEmpty();
    }

    @Test
    void no_question_when_added_by_hand() throws Exception {
        UpdateUnitProviderFactory.getDefault().create(
            "by_hand", "Mine", java.net.URI.create(UpdateCenterOptIn.CATALOG_URL).toURL()
        );

        start("one", "1.0", true);

        then(questions).isEmpty();
        then(providers()).hasSize(1);
    }

    // --------------------------------------------------------- private methods

    private void start(final String plugin, final String version, final boolean answer) {
        final Predicate<String> confirm = question -> {
            questions.add(question);
            return answer;
        };
        new UpdateCenterOptIn(plugin, version, confirm).run();
    }

    private void nextSession() {
        System.clearProperty(UpdateCenterOptIn.SESSION_ASKED);
    }

    private List<UpdateUnitProvider> providers() {
        return UpdateUnitProviderFactory.getDefault().getUpdateUnitProviders(false);
    }
}
