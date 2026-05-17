package com.example.harvestbook.core.tracking.permission

import android.app.AppOpsManager
import android.content.Context
import android.os.Process

class UsagePermissionChecker(private val context: Context) {
    fun isGranted(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName,
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }
}
