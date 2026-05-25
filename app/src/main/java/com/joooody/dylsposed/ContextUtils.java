package com.joooody.dylsposed;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;

final class ContextUtils {
    private ContextUtils() {
    }

    static Activity findActivity(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
        }
        return current instanceof Activity ? (Activity) current : null;
    }
}
