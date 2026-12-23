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

/**
 * Provides a curated, out-of-the-box list of supported LLM web chat providers.
 * <p>
 * Host applications can obtain the predefined providers and pass them to the
 * QuickQuestion component through its entries property.
 */

public enum Provider {
    CHATGPT("ChatGPT", "https://chatgpt.com"),
    CLAUDE("Claude", "https://claude.ai"),
    GEMINI("Gemini", "https://gemini.google.com"),
    MISTRAL("Mistral", "https://chat.mistral.ai/chat"),
    PERPLEXITY("Perplexity", "https://www.perplexity.ai");

    public final String displayName;
    public final String url;

    Provider(final String displayName, final String url) {
        this.displayName = displayName;
        this.url = url;
    }
}
