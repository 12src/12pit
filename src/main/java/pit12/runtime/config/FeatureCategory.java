/*
 * This file is part of 12pit.
 *
 * Copyright (C) 2026 The 12pit Authors and contributors <https://github.com/12src/12pit>
 *
 * 12pit is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * 12pit is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with 12pit. If not, see <https://www.gnu.org/licenses/>.
 */
package pit12.runtime.config;

import static pit12.runtime.languages.Languages.source;

import pit12.runtime.languages.Languages;

public enum FeatureCategory {
    COMBAT("combat", source("Combat")),
    RENDER("render", source("Render")),
    PROVIDER("provider", source("Provider")),
    MISC("misc", source("Misc")),
    PATCH("patch", source("Patch"));

    private final String id;
    private final String originalDisplayName;
    private String displayName;

    FeatureCategory(String id, String displayName) {
        this.id = id;
        originalDisplayName = displayName;
        this.displayName = displayName;
    }

    void localize(Languages language) {
        displayName = language.translate(originalDisplayName);
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public String originalDisplayName() {
        return originalDisplayName;
    }
}
