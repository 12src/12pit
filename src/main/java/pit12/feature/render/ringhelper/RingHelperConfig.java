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
package pit12.feature.render.ringhelper;

import static pit12.runtime.languages.Languages.source;

import pit12.runtime.config.BooleanSetting;
import pit12.runtime.config.ColorSetting;
import pit12.runtime.config.FeatureCategory;
import pit12.runtime.config.FeatureConfig;

public final class RingHelperConfig extends FeatureConfig {
    private final BooleanSetting holdingBlocksOnly;
    private final BooleanSetting nearMidOnly;
    private final ColorSetting color;

    public RingHelperConfig() {
        super("ringhelper", source("Ring Helper"), FeatureCategory.RENDER,
                source("Highlights gaps above the middle ring."));
        holdingBlocksOnly =
                booleanSetting("holding_blocks_only", source("Only while holding blocks"),
                        source("Shows the ring only while holding a block."), true);
        nearMidOnly = booleanSetting("near_mid_only", source("Only near mid"),
                source("Shows the ring only near the middle."), true);
        color = colorPickerSetting("color", source("Ring color"),
                source("Color and opacity of the ring outlines."), 0xB0C2E7FF);
    }

    public boolean holdingBlocksOnly() {
        return holdingBlocksOnly.get();
    }

    public boolean nearMidOnly() {
        return nearMidOnly.get();
    }

    public int color() {
        return color.get();
    }
}
