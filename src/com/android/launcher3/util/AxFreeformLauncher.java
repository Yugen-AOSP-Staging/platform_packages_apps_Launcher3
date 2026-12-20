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
package com.android.launcher3.util;

import android.app.ActivityOptions;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.app.WindowConfiguration;

/** Launches an app in a freeform window without requiring an Axion framework helper. */
public final class AxFreeformLauncher {
    private static final String TAG = "AxFreeformLauncher";

    private AxFreeformLauncher() {}

    public static void launch(Context context, String packageName) {
        launch(context, packageName, null);
    }

    public static void launch(Context context, String packageName, String className) {
        Intent intent;
        if (className != null) {
            intent = new Intent().setComponent(new ComponentName(packageName, className));
        } else {
            intent = context.getPackageManager().getLaunchIntentForPackage(packageName);
        }
        if (intent == null) {
            return;
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        ActivityOptions options = ActivityOptions.makeBasic();
        options.setLaunchWindowingMode(WindowConfiguration.WINDOWING_MODE_FREEFORM);
        try {
            context.startActivity(intent, options.toBundle());
        } catch (RuntimeException e) {
            Log.w(TAG, "Unable to launch " + packageName + " in freeform", e);
        }
    }
}
