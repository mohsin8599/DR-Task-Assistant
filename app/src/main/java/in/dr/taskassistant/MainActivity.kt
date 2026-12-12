package in.dr.taskassistant
import android.app.*
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
class MainActivity : AppCompatActivity() {
    private val dao by lazy { AppDatabase.get(this).taskDao() }
    private lateinit var list: LinearLayout
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32, 40, 32, 24) }
        layout.addView(TextView(this).apply { text = "DR Task Assistant"; textSize = 26f })
        layout.addView(TextView(this).apply { text = "पहला Prototype • Task आपके फोन में सेव होंगे"; textSize = 14f })
        layout.addView(Button(this).apply { text = "＋ नया Task बनाएँ"; setOnClickListener { createTaskDialog() } })
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        layout.addView(list)
        setContentView(ScrollView(this).apply { addView(layout) })
        if (android.os.Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 100)
        }
        lifecycleScope.launch {
            dao.observeAll().collect { tasks ->
                list.removeAllViews()
                tasks.forEach { task ->
                    val row = LinearLayout(this@MainActivity).apply { orientation = LinearLayout.VERTICAL; setPadding(0, 20, 0, 20) }
                    val date = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(task.dueAtMillis))
                    row.addView(TextView(this@MainActivity).apply { text = "${task.title}\n$date • ${if (task.status == "DONE") "पूरा" else "बाकी"}"; textSize = 17f })
                    val actions = LinearLayout(this@MainActivity)
                    actions.addView(Button(this@MainActivity).apply { text = "Done"; setOnClickListener { lifecycleScope.launch { dao.markDone(task.id) } } })
                    actions.addView(Button(this@MainActivity).apply { text = "Reschedule"; setOnClickListener { chooseDateTime { t -> lifecycleScope.launch { dao.reschedule(task.id, t); ReminderScheduler.schedule(this@MainActivity, task.id, task.title, t) } } } })
                    row.addView(actions); list.addView(row)
                }
            }
        }
    }
    private fun createTaskDialog() {
        val input = EditText(this).apply { hint = "जैसे: मरुधर इलेक्ट्रिकल्स जाना है" }
        AlertDialog.Builder(this).setTitle("नया Task").setView(input)
            .setPositiveButton("तारीख और समय चुनें") { _, _ ->
                val title = input.text.toString().trim()
                if (title.isNotEmpty()) chooseDateTime { time ->
                    lifecycleScope.launch {
                        val id = dao.insert(TaskEntity(title = title, dueAtMillis = time))
                        ReminderScheduler.schedule(this@MainActivity, id, title, time)
                    }
                }
            }.setNegativeButton("रद्द", null).show()
    }
    private fun chooseDateTime(onSelected: (Long) -> Unit) {
        val now = Calendar.getInstance()
        DatePickerDialog(this, { _, year, month, day ->
            TimePickerDialog(this, { _, hour, minute ->
                val cal = Calendar.getInstance().apply { set(year, month, day, hour, minute, 0); set(Calendar.MILLISECOND, 0) }
                onSelected(cal.timeInMillis)
            }, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), false).show()
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).show()
    }
}
