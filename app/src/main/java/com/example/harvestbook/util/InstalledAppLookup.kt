package com.example.harvestbook.util

import android.content.Context
import android.content.pm.PackageManager

class InstalledAppLookup(private val context: Context) {
    fun installedPackages(): Set<String> =
        context.packageManager
            .getInstalledPackages(PackageManager.PackageInfoFlags.of(0))
            .map { it.packageName }
            .toSet()
}
