package com.wdullaer.materialdatepicker;


import android.content.Context;
import android.graphics.Typeface;
import androidx.collection.SimpleArrayMap;

/*
    Each call to Typeface.createFromAsset will load a new instance of the typeface into memory,
    and this memory is not consistently get garbage collected
    http://code.google.com/p/android/issues/detail?id=9904
    (It states released but even on Lollipop you can see the typefaces accumulate even after
    multiple GC passes)
    You can detect this by running:
    adb shell dumpsys meminfo com.your.packagenage
    You will see output like:
     Asset Allocations
        zip:/data/app/com.your.packagenage-1.apk:/assets/Roboto-Medium.ttf: 125K
        zip:/data/app/com.your.packagenage-1.apk:/assets/Roboto-Medium.ttf: 125K
        zip:/data/app/com.your.packagenage-1.apk:/assets/Roboto-Medium.ttf: 125K
        zip:/data/app/com.your.packagenage-1.apk:/assets/Roboto-Regular.ttf: 123K
        zip:/data/app/com.your.packagenage-1.apk:/assets/Roboto-Medium.ttf: 125K
*/
public class TypefaceHelper {

    private static final SimpleArrayMap<String, Typeface> cache = new SimpleArrayMap<>();

    /** System font families that must be loaded via Typeface.create() instead of createFromAsset(). */
    private static final java.util.Set<String> SYSTEM_FONTS = new java.util.HashSet<>(java.util.Arrays.asList(
            "sans-serif", "sans-serif-light", "sans-serif-thin", "sans-serif-medium",
            "sans-serif-condensed", "sans-serif-condensed-light",
            "serif", "monospace", "serif-monospace", "casual", "cursive", "sans-serif-smallcaps"
    ));

    public static Typeface get(Context c, String name) {
        synchronized (cache) {
            if (!cache.containsKey(name)) {
                Typeface t;
                if (SYSTEM_FONTS.contains(name)) {
                    t = Typeface.create(name, Typeface.NORMAL);
                } else {
                    t = Typeface.createFromAsset(
                            c.getAssets(), String.format("fonts/%s.ttf", name));
                }
                cache.put(name, t);
                return t;
            }
            return cache.get(name);
        }
    }
}
