/*
 * Copyright 2025-2026 AxionOS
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
package com.android.launcher3

import android.content.Context
import com.android.axion.iconloader.AdaptiveIconHelper
import com.android.axion.iconloader.ThemedIconSettings
import com.android.launcher3.LauncherPrefs.Companion.backedUpItem

object LauncherPrefsExt {
    @JvmField
    val ICON_PACK_PACKAGE =
        backedUpItem("pref_icon_pack_package", "", EncryptionType.SECURE_SETTINGS)
    @JvmField
    val THEMED_ICONS_ENABLED =
        backedUpItem(ThemedIconSettings.KEY_THEMED_ICONS, false, EncryptionType.SECURE_SETTINGS)
    @JvmField
    val THEMED_ICON_PACK =
        backedUpItem("themed_icon_pack", "", EncryptionType.SECURE_SETTINGS)
    @JvmField
    val THEMED_ICON_SCALE =
        backedUpItem(
            ThemedIconSettings.KEY_ICON_SCALE,
            ThemedIconSettings.DEFAULT_ICON_SCALE,
            EncryptionType.SECURE_SETTINGS,
        )
    @JvmField
    val THEMED_ICON_BACKGROUND_COLOR =
        backedUpItem(ThemedIconSettings.KEY_BACKGROUND_COLOR, 0, EncryptionType.SECURE_SETTINGS)
    @JvmField
    val THEMED_ICON_BACKGROUND_COLOR_SOURCE =
        backedUpItem(
            ThemedIconSettings.KEY_BACKGROUND_COLOR_SOURCE,
            ThemedIconSettings.COLOR_PRESET_AXICONS,
            EncryptionType.SECURE_SETTINGS,
        )
    @JvmField
    val THEMED_ICON_FOREGROUND_COLOR =
        backedUpItem(ThemedIconSettings.KEY_FOREGROUND_COLOR, 0, EncryptionType.SECURE_SETTINGS)
    @JvmField
    val THEMED_ICON_FOREGROUND_COLOR_SOURCE =
        backedUpItem(
            ThemedIconSettings.KEY_FOREGROUND_COLOR_SOURCE,
            ThemedIconSettings.COLOR_PRESET_AXICONS,
            EncryptionType.SECURE_SETTINGS,
        )
    @JvmField
    val THEMED_ICON_COLOR_PRESET =
        backedUpItem(
            ThemedIconSettings.KEY_COLOR_PRESET,
            ThemedIconSettings.COLOR_PRESET_AXICONS,
            EncryptionType.SECURE_SETTINGS,
        )
    @JvmField
    val ICON_OVERRIDES =
        backedUpItem("launcher_icon_overrides", "{}", EncryptionType.SECURE_SETTINGS)
    @JvmField
    val DISABLE_ADAPTIVE_ICONS =
        backedUpItem("pref_disable_adaptive_icons", false, EncryptionType.SECURE_SETTINGS)

    @JvmStatic fun isAdaptiveDisabled(context: Context): Boolean =
        AdaptiveIconHelper.isAdaptiveDisabled(context)
}
