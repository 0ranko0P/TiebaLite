package com.huanchengfly.tieba.post.activities

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.huanchengfly.tieba.post.App.Companion.INSTANCE
import com.huanchengfly.tieba.post.core.data.di.settingRepository
import kotlinx.coroutines.runBlocking
import kotlin.math.abs

abstract class BaseActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context?) {
        super.attachBaseContext(newBase)
        if (newBase != null) {
            overrideFontScaleOneShot(newBase)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        INSTANCE.addActivity(this)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
    }

    override fun onDestroy() {
        super.onDestroy()
        INSTANCE.removeActivity(this)
    }

    private fun overrideFontScaleOneShot(baseContext: Context) {
        val settingsRepo = baseContext.settingRepository
        runCatching {
            // Block the Main thread to avoid IllegalStateException in ContextThemeWrapper
            val fontScale = runBlocking { settingsRepo.fontScale.snapshot() }
            val currentFontScale = baseContext.resources.configuration.fontScale
            if (abs(currentFontScale - fontScale) > 0.01f) {
                val fontConfig = Configuration()
                fontConfig.fontScale = fontScale
                applyOverrideConfiguration(fontConfig)
            }
        }
        .onFailure { it.printStackTrace() }
    }
}