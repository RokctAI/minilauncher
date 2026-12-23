# Keep device_info plugin classes
-keep class io.flutter.plugins.deviceinfo.** { *; }

# Keep plugin classes in general
-keep class io.flutter.plugins.** { *; }
-keep class io.flutter.plugin.**  { *; }

# Additional common rules for Flutter apps
-keep class androidx.lifecycle.** { *; }
-keep class androidx.core.** { *; }
-keep class androidx.fragment.** { *; }

# Optional HMS/EMUI and BouncyCastle paths referenced by Huawei SDKs but not
# bundled; guarded at runtime, so suppress R8's missing-class errors.
-dontwarn com.huawei.android.os.**
-dontwarn com.huawei.hianalytics.**
-dontwarn com.huawei.libcore.io.**
-dontwarn org.bouncycastle.**

# launch_sdk's platform bridges, resolved by name in base_sdk's MainActivity
# (registerOptionalBridges). R8 sees no reference to them, so without a keep
# they are shrunk out of the release build and the launcher's
# rokct.launch_sdk/default_home and app_changes channels have no handler:
# every installed-app check comes back empty, hiding Calculator,
# Productivity and the manager (Ray, 2026-10-17: "it doesnt show
# calculator, productivity even though manager is installed"). Same rules
# as core's base/dart template, which the installer does not apply because
# this app tracks its own copy of this file. The class name must survive
# obfuscation, and `public *` keeps both the Kotlin `object` INSTANCE and a
# @JvmStatic register.
-keep,allowoptimization class **.DefaultHomeBridge { public *; }
-keep,allowoptimization class **.AppChangesBridge { public *; }
-keep,allowoptimization class **.LauncherVerseWidgetBridge { public *; }
-keep,allowoptimization class **.LauncherPhoneBridge { public *; }
-keep,allowoptimization class **.LauncherStickBridge { public *; }
-keep,allowoptimization class **.NotifyLook { public *; }
-keep,allowoptimization class **.OnePressBridge { public *; }
-keep,allowoptimization class **.NotificationBadgeBridge { public *; }
-keep class **.LauncherInCallService { *; }

# Flutter embedding entry points. The embedding is reached reflectively (the
# Activity/Application classes named in AndroidManifest.xml, the generated
# plugin registrant, and the JNI bridge), so R8 cannot see the references and
# strips or renames them in release builds.
-keep class io.flutter.embedding.** { *; }
-keep class io.flutter.embedding.engine.** { *; }
-keep class io.flutter.embedding.android.** { *; }

# HMS keep rules (hms_sdk is enabled for this app). The Huawei SDKs resolve
# their own classes by name and serialise/deserialise model types via
# reflection, so -dontwarn alone is not enough: the classes must survive R8 or
# the availability check and the push registration fail at runtime in release.
-keep class com.huawei.** { *; }
-keep class com.huawei.hms.** { *; }
-keep class com.huawei.agconnect.** { *; }
-dontwarn com.huawei.**

# Reflective lookups above need their metadata intact.
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Flutter deferred components reference Play Core; this app ships none of them.
# The -keep on io.flutter.embedding.** above retains
# FlutterPlayStoreSplitApplication and PlayStoreDeferredComponentManager, whose
# Play Core references R8 would otherwise have shrunk away unreferenced.
-dontwarn com.google.android.play.core.**
