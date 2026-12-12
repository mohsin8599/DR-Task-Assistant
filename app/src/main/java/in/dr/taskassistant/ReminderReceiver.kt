package in.dr.taskassistant
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import java.util.Locale
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("task_title") ?: "आपका एक काम"
        lateinit var tts: TextToSpeech
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts.setLanguage(Locale("hi", "IN"))
                tts.speak("सर, आपके काम का समय होने वाला है। $title। कृपया अपना काम पूरा करें।",
                    TextToSpeech.QUEUE_FLUSH, null, "dr_task_reminder")
            }
        }
    }
}
