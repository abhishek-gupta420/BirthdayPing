package com.abhi.bdaywishing.worker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.abhi.bdaywishing.util.PreferenceManager
import com.abhi.bdaywishing.util.WorkerUtils
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject
    lateinit var preferenceManager: PreferenceManager

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            WorkerUtils.scheduleDailyBirthdayWorker(context, preferenceManager)
        }
    }
}
