package app.celldemo

import android.Manifest
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(48, 48, 48, 48) }
        col.addView(TextView(this).apply { text = "Add the widget to your home screen, then tap it."; textSize = 18f; gravity = Gravity.CENTER })
        col.addView(Button(this).apply { text = "Add widget"; setOnClickListener { pin() } })
        setContentView(col)
        if (intent.getBooleanExtra("pin", false)) pin()
    }
    private fun pin() {
        val m = AppWidgetManager.getInstance(this)
        if (m.isRequestPinAppWidgetSupported) m.requestPinAppWidget(ComponentName(this, CellWidget::class.java), null, null)
    }
}
