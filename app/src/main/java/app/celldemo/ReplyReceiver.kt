package app.celldemo

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.SystemClock
import android.util.Log
import androidx.core.app.RemoteInput
import java.io.File
import java.util.Random

class ReplyReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, i: Intent) {
        val text = RemoteInput.getResultsFromIntent(i)?.getCharSequence("text")?.toString()?.trim().orEmpty()
        val pr = goAsync()
        Thread {
            try { if (text.isNotEmpty()) Morph.run(ctx, text) } finally {
                ctx.getSystemService(NotificationManager::class.java).cancel(TapActivity.ID)   // the notification goes away, no follow-up
                pr.finish()
            }
        }.start()
    }
}

object Morph {
    const val STEPS = 20; const val STEP_MS = 50L   // ~1 s total
    fun run(ctx: Context, text: String, dump: File? = null): Boolean {
        val old = Code.load(ctx); val new = Code.render(text) ?: return false
        val n = Code.GRID; val cell = Code.SIZE / n
        val order = (0 until n * n).shuffled(Random(text.hashCode().toLong()))
        val cur = old.copy(Bitmap.Config.ARGB_8888, true); val cv = Canvas(cur)
        val per = order.size / STEPS
        val t0 = SystemClock.elapsedRealtime()
        for (s in 1..STEPS) {
            val from = (s - 1) * per; val to = if (s == STEPS) order.size else s * per
            for (k in from until to) { val c = order[k]; val x = (c % n) * cell; val y = (c / n) * cell
                val r = android.graphics.Rect(x, y, x + cell, y + cell); cv.drawBitmap(new, r, r, null) }
            CellWidget.push(ctx, cur)
            val t = SystemClock.elapsedRealtime() - t0
            Log.i("CELL", "step=$s t=${t}ms cellsChanged=${to - from} total=$to")
            dump?.let { d -> File(d, "f_%02d.png".format(s)).outputStream().use { cur.compress(Bitmap.CompressFormat.PNG, 100, it) } }
            val wait = s * STEP_MS - (SystemClock.elapsedRealtime() - t0); if (wait > 0) Thread.sleep(wait)
        }
        Code.save(ctx, new); CellWidget.push(ctx, new)
        Log.i("CELL", "done total=${SystemClock.elapsedRealtime() - t0}ms")
        return true
    }
}
