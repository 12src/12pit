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
package pit12.feature.render.eventlist;

import static pit12.runtime.languages.Languages.source;

import java.util.EnumMap;
import java.util.Map;
import pit12.runtime.config.BooleanSetting;
import pit12.runtime.config.ChoiceSetting;
import pit12.runtime.config.ChoiceSetting.Choice;
import pit12.runtime.config.FeatureCategory;
import pit12.runtime.config.FeatureConfig;
import pit12.runtime.config.HudAnchor;
import pit12.runtime.config.HudConfig;
import pit12.runtime.config.IntegerSetting;
import pit12.runtime.config.StringSetting;

public final class EventListConfig extends FeatureConfig {
    private final HudConfig hud;
    final BooleanSetting showDayNight;
    final BooleanSetting showIcons;
    final BooleanSetting showColors;
    final BooleanSetting zeroPadding;
    final IntegerSetting eventCount;
    final ChoiceSetting timeFormat;
    final StringSetting endpoint;
    private final BooleanSetting showMajorEvents;
    private final BooleanSetting showMinorEvents;
    private final Map<EventType, BooleanSetting> shownEvents = new EnumMap<>(EventType.class);

    public EventListConfig() {
        super("eventlist", source("Event List HUD"), FeatureCategory.RENDER,
                source("Shows upcoming and active Pit events."));
        subcategory("display", source("Display"));
        hud = hudConfig("event_list", HudAnchor.TOP_RIGHT, -6, 6, true);
        eventCount = integerSliderSetting("event_count", source("Event count"),
                source("Number of event rows shown."), 6, 1, 20, 1);
        showDayNight = booleanSetting("show_day_night", source("Show day and night"),
                source("Shows Day or Night and the time remaining above the events."), true);
        showIcons = booleanSetting("show_icons", source("Show status icons"),
                source("Shows icons for upcoming, preparing, and active events."), true);
        showColors = booleanSetting("show_colors", source("Show event colors"),
                source("Uses each event's color for its name."), true);
        zeroPadding = booleanSetting("zero_padding", source("Pad time with zeros"),
                source("Pads each part of a countdown to at least two digits."), true);
        timeFormat = choiceSetting("time_format", source("Time format"),
                source("Countdowns turn into Preparing or Active when they end."), 0,
                new Choice(0, source("Countdown")), new Choice(1, source("Local time (24-hour)")),
                new Choice(2, source("Countdown and local time")));
        subcategory("filter", source("Filter"));
        section("major_events", source("Major events"));
        showMajorEvents = booleanSetting("show_major_events", source("Show major events"),
                source("Shows major events in the list."), true);
        for (EventType type : EventType.values()) {
            if (type.major) {
                shownEvents.put(type, booleanSetting("show_" + type.id, type.displayName,
                        source("Shows this event in the list."), true));
            }
        }
        section("minor_events", source("Minor events"));
        showMinorEvents = booleanSetting("show_minor_events", source("Show minor events"),
                source("Shows minor events in the list."), true);
        for (EventType type : EventType.values()) {
            if (!type.major) {
                shownEvents.put(type, booleanSetting("show_" + type.id, type.displayName,
                        source("Shows this event in the list."), true));
            }
        }
        subcategory("source", source("Source"));
        endpoint = stringSetting("endpoint", source("Endpoint"),
                source("Event feed URL. Leave blank to use 12pit's service."), "");
    }

    HudConfig hud() {
        return hud;
    }

    boolean shows(PitEvent event) {
        return shownEvents.get(event.type).get()
                && (event.major ? showMajorEvents.get() : showMinorEvents.get());
    }
}
