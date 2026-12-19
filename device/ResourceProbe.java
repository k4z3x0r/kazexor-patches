package io.kazexor.probe;

import android.app.Activity;
import android.app.Instrumentation;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.Context;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import android.os.Bundle;
import org.xmlpull.v1.XmlPullParser;

/** Chỉ đọc khai báo công khai của hai ứng dụng trên máy thử. */
public final class ResourceProbe extends Instrumentation {
    @Override public void onCreate(Bundle args) {
        super.onCreate(args);
        start();
    }

    @Override public void onStart() {
        Bundle result = new Bundle();
        try {
            Context context = getTargetContext();
            float density = context.getResources().getDisplayMetrics().density;
            int count = 0;
            for (AppWidgetProviderInfo provider : AppWidgetManager.getInstance(context).getInstalledProviders()) {
                if (!"com.locket.Locket.Widget".equals(provider.provider.getClassName())) continue;
                count++;
                int expected = Math.round(48 * density);
                result.putString("widget", provider.minResizeWidth + "x" + provider.minResizeHeight
                        + " px, density " + density + ", grid " + provider.targetCellWidth + "x" + provider.targetCellHeight);
                if (Math.abs(provider.minResizeWidth - expected) > 1 ||
                    Math.abs(provider.minResizeHeight - expected) > 1 ||
                    provider.targetCellWidth != 2 || provider.targetCellHeight != 2 ||
                    provider.resizeMode != AppWidgetProviderInfo.RESIZE_BOTH) {
                    throw new IllegalStateException("widget metadata");
                }
            }
            if (count != 1) throw new IllegalStateException("widget provider count");
            Resources res = context.getPackageManager().getResourcesForApplication("com.zing.zalo");
            int xml = res.getIdentifier("sharing_shortcut", "xml", "com.zing.zalo");
            int roots = 0;
            int targets = 0;
            try (XmlResourceParser parser = res.getXml(xml)) {
                while (parser.next() != XmlPullParser.END_DOCUMENT) {
                    if (parser.getEventType() != XmlPullParser.START_TAG) continue;
                    if ("share-target".equals(parser.getName())) targets++;
                    if ("shortcuts".equals(parser.getName())) roots++;
                }
            }
            result.putString("zalo", roots + " shortcuts, " + targets + " share-target");
            if (roots != 1 || targets != 0) throw new IllegalStateException("sharing metadata");
            finish(Activity.RESULT_OK, result);
        } catch (Exception error) {
            result.putString("failure", error.getClass().getSimpleName() + ": " + error.getMessage());
            finish(Activity.RESULT_CANCELED, result);
        }
    }
}
