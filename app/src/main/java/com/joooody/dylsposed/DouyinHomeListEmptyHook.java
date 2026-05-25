package com.joooody.dylsposed;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public final class DouyinHomeListEmptyHook implements IXposedHookLoadPackage {
    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!ModuleConstants.TARGET_PACKAGE.equals(lpparam.packageName)) {
            return;
        }

        Class<?> abstractAdapterClass = XposedHelpers.findClassIfExists(
                ModuleConstants.ABSTRACT_FEED_ADAPTER_CLASS,
                lpparam.classLoader
        );
        Class<?> videoSnapshotAdapterClass = XposedHelpers.findClassIfExists(
                ModuleConstants.VIDEO_SNAPSHOT_ADAPTER_CLASS,
                lpparam.classLoader
        );
        if (abstractAdapterClass == null) {
            XposedBridge.log(ModuleConstants.TAG + ": AbstractFeedAdapter missing");
            return;
        }

        XposedBridge.hookAllConstructors(abstractAdapterClass,
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        PreciseHomeFeedAdapterRegistry.registerIfTarget(param.thisObject, param.args);
                    }
                });

        XC_MethodHook countHook = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (PreciseHomeFeedAdapterRegistry.shouldForceEmpty(param.thisObject)) {
                    param.setResult(0);
                }
            }
        };

        XposedBridge.hookAllMethods(abstractAdapterClass, ModuleConstants.GET_COUNT_METHOD, countHook);
        if (videoSnapshotAdapterClass != null) {
            XposedBridge.hookAllMethods(videoSnapshotAdapterClass, ModuleConstants.GET_COUNT_METHOD, countHook);
        }
        XposedBridge.log(ModuleConstants.TAG + ": precise hooks installed for " + lpparam.packageName);
    }
}
