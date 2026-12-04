package app.celldemo

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class CellWidget : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        val rv = RemoteViews(ctx.packageName, R.layout.widget)
        rv.setImageViewBitmap(R.id.img, Code.load(ctx))
        val pi = PendingIntent.getActivity(ctx, 0, Intent(ctx, TapActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        rv.setOnClickPendingIntent(R.id.root, pi)
        mgr.updateAppWidget(ids, rv)
    }
    companion object {
        fun ids(ctx: Context): IntArray = AppWidgetManager.getInstance(ctx).getAppWidgetIds(ComponentName(ctx, CellWidget::class.java))
        fun push(ctx: Context, b: android.graphics.Bitmap) {
            val rv = RemoteViews(ctx.packageName, R.layout.widget); rv.setImageViewBitmap(R.id.img, b)
            AppWidgetManager.getInstance(ctx).partiallyUpdateAppWidget(ids(ctx), rv)
        }
    }
}
