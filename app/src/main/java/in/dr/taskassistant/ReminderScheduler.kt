package in.dr.taskassistant
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
object ReminderScheduler {
    fun schedule(context: Context, taskId: Long, title: String, dueAt: Long) {
        val triggerAt = (dueAt - 5 * 60 * 1000L).coerceAtLeast(System.currentTimeMillis() + 1000)
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("task_id", taskId); putExtra("task_title", title)
        }
        val pi = PendingIntent.getBroadcast(context, taskId.toInt(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (Build.VERSION.SDK_INT >= 23) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        else am.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pi)
    }
}
