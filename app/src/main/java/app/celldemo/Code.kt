package app.celldemo

import android.content.Context
import android.graphics.*
import app.combcode.Native
import java.io.File

object Code {
    const val SIZE = 300
    const val GRID = 20            // 20 x 20 = 400 cells swapped
    const val DEFAULT = "https://getcombcode.github.io/"

    fun render(text: String): Bitmap? {
        val raw = text.take(1500).toByteArray(Charsets.UTF_8)
        val r = Native.encode(raw, -1, 1, 0, 12) ?: return null
        val cw = r[0]; val ch = r[1]
        val code = Bitmap.createBitmap(IntArray(cw * ch) { r[2 + it] or 0xFF000000.toInt() }, cw, ch, Bitmap.Config.ARGB_8888)
        val out = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        val c = Canvas(out); c.drawColor(Color.WHITE)
        val inner = SIZE * 0.92f; val s = minOf(inner / cw, inner / ch)
        val w = cw * s; val h = ch * s
        c.drawBitmap(code, null, RectF((SIZE - w) / 2, (SIZE - h) / 2, (SIZE + w) / 2, (SIZE + h) / 2), Paint(Paint.FILTER_BITMAP_FLAG))
        return out
    }
    private fun f(ctx: Context) = File(ctx.filesDir, "current.png")
    fun load(ctx: Context): Bitmap = (if (f(ctx).exists()) BitmapFactory.decodeFile(f(ctx).path) else null) ?: render(DEFAULT)!!.also { save(ctx, it) }
    fun save(ctx: Context, b: Bitmap) { f(ctx).outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) } }
}
