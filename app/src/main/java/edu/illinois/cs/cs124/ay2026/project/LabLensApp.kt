package edu.illinois.cs.cs124.ay2026.project

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate

/** Application entry point — sets dark mode behaviour once before any Activity is created. */
class LabLensApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Follow the system light/dark setting on all API levels we support.
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
    }
}
