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
package com.android.quickstep.util

import android.content.Context
import android.database.ContentObserver
import android.provider.Settings
import android.util.Log
import com.android.launcher3.concurrent.annotations.Ui
import com.android.launcher3.dagger.ApplicationContext
import com.android.launcher3.dagger.LauncherAppSingleton
import com.android.launcher3.util.AxFeatureFlags
import com.android.launcher3.util.DaggerSingletonTracker
import java.lang.Runnable
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executor
import javax.inject.Inject

@LauncherAppSingleton
class AxSandboxState
@Inject
constructor(
    @ApplicationContext private val context: Context,
    @Ui private val uiExecutor: Executor,
    lifecycle: DaggerSingletonTracker,
) {
    private val enabled = AxFeatureFlags.ENABLE_SANDBOX_APP_LOCK
    private val sandboxManager: Any? =
        if (enabled) {
            try {
                context.getSystemService(Class.forName("android.app.AxSandboxManager"))
            } catch (t: Throwable) {
                Log.w(TAG, "AxSandboxManager unavailable", t)
                null
            }
        } else {
            null
        }
    private val lockCache = ConcurrentHashMap<String, Boolean>()
    private val listeners = CopyOnWriteArrayList<Runnable>()

    private val configObserver =
        object : ContentObserver(null) {
            override fun onChange(selfChange: Boolean) {
                lockCache.clear()
                dispatchChanged()
            }
        }

    init {
        if (enabled) {
            context.contentResolver.registerContentObserver(
                Settings.Secure.getUriFor(SETTING_SANDBOX_CONFIG),
                false,
                configObserver,
            )
            lifecycle.addCloseable {
                context.contentResolver.unregisterContentObserver(configObserver)
            }
        }
    }

    fun addChangeListener(listener: Runnable) {
        if (enabled) listeners.addIfAbsent(listener)
    }

    fun removeChangeListener(listener: Runnable) {
        listeners.remove(listener)
    }

    fun hasAppLock(packageName: String?, userId: Int): Boolean {
        if (!enabled || packageName.isNullOrBlank()) return false
        val cacheKey = "$packageName:$userId"
        lockCache[cacheKey]?.let { return it }
        val hasLock = getHasAppLock(packageName, userId)
        lockCache[cacheKey] = hasLock
        return hasLock
    }

    private fun getHasAppLock(packageName: String, userId: Int): Boolean {
        val manager = sandboxManager ?: return false
        try {
            val state =
                manager.javaClass
                    .getMethod("getAppLockState", String::class.java, Int::class.javaPrimitiveType)
                    .invoke(manager, packageName, userId)
            return state?.javaClass?.getMethod("hasAppLock")?.invoke(state) as? Boolean
                ?: false
        } catch (t: Throwable) {
            Log.w(TAG, "getHasAppLock failed", t)
            return false
        }
    }

    private fun dispatchChanged() {
        uiExecutor.execute { listeners.forEach { it.run() } }
    }

    private companion object {
        const val TAG = "AxSandboxState"
        const val SETTING_SANDBOX_CONFIG = "sandbox_config"
    }
}
