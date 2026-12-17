package com.eman.medminder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

// Alarms are erased when the phone restarts, so we schedule them again here.
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;
        PendingResult pending = goAsync();
        Context app = context.getApplicationContext();
        AppDatabase.EXECUTOR.execute(() -> {
            try {
                for (Medicine m : AppDatabase.get(app).medicineDao().getAllNow()) {
                    ReminderScheduler.schedule(app, m);
                }
            } finally {
                pending.finish();
            }
        });
    }
}
