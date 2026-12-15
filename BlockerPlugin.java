package com.binu.tracker;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.provider.Settings;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.util.HashSet;
import java.util.Set;

@CapacitorPlugin(name = "Blocker")
public class BlockerPlugin extends Plugin {

    @PluginMethod
    public void getApps(PluginCall call) {
        PackageManager pm = getContext().getPackageManager();
        Intent i = new Intent(Intent.ACTION_MAIN);
        i.addCategory(Intent.CATEGORY_LAUNCHER);
        JSArray list = new JSArray();
        Set<String> seen = new HashSet<>();
        for (ResolveInfo r : pm.queryIntentActivities(i, 0)) {
            String p = r.activityInfo.packageName;
            if (p.equals(getContext().getPackageName()) || !seen.add(p)) continue;
            JSObject o = new JSObject();
            o.put("pkg", p);
            o.put("name", r.loadLabel(pm).toString());
            list.put(o);
        }
        JSObject res = new JSObject();
        res.put("apps", list);
        call.resolve(res);
    }

    @PluginMethod
    public void setBlocking(PluginCall call) {
        Set<String> s = new HashSet<>();
        JSArray arr = call.getArray("packages");
        try { for (int i = 0; arr != null && i < arr.length(); i++) s.add(arr.getString(i)); } catch (Exception e) { }
        long until = 0;
        try { until = Long.parseLong(call.getString("until", "0")); } catch (Exception e) { }
        getContext().getSharedPreferences("blk", 0).edit().putStringSet("pk", s).putLong("until", until).apply();
        call.resolve();
    }

    @PluginMethod
    public void isEnabled(PluginCall call) {
        String en = Settings.Secure.getString(getContext().getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        JSObject res = new JSObject();
        res.put("enabled", en != null && en.contains(getContext().getPackageName() + "/"));
        call.resolve(res);
    }

    @PluginMethod
    public void openSettings(PluginCall call) {
        Intent i = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        getContext().startActivity(i);
        call.resolve();
    }
}
