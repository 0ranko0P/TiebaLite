# 代码混淆压缩比，在0~7之间
-optimizationpasses 5

#google推荐算法
-optimizations !code/simplification/arithmetic,!code/simplification/cast,!field/*,!class/merging/*
# 避免混淆Annotation、内部类、泛型、匿名类
-keepattributes *Annotation*,InnerClasses,Signature,EnclosingMethod,Exceptions
# 重命名抛出异常时的文件名称
-renamesourcefileattribute Source
# 抛出异常时保留代码行号
-keepattributes SourceFile,LineNumberTable

# 保持自定义控件类不被混淆
-keepclassmembers class * extends android.view.View {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
    public <init>(android.content.Context, android.util.AttributeSet, int, int);
    public void set*(...);
    *** get*();
}

# 保留R下面的资源
-keepclassmembers class **.R$* {
    public static <fields>;
}
# 保留四大组件，自定义的Application等这些类不被混淆
# -keep public class * extends android.app.Fragment
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider

# 对于带有回调函数的onXXEvent、**On*Listener的，不能被混淆
-keepclassmembers class * {
    void *(**On*Event);
    void *(**On*Listener);
}
# 保留本地native方法不被混淆
-keepclasseswithmembers class * {
    native <methods>;
}

# 保留Parcelable序列化类不被混淆
-keepclassmembers class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator CREATOR;
}

-keepclassmembers class * implements java.io.Serializable {
   static final long serialVersionUID;
   private static final java.io.ObjectStreamField[]   serialPersistentFields;
   private void writeObject(java.io.ObjectOutputStream);
   private void readObject(java.io.ObjectInputStream);
   java.lang.Object writeReplace();
   java.lang.Object readResolve();
}

#assume no side effects:删除android.util.Log输出的日志
-assumenosideeffects class android.util.Log {
    public static *** v(...);
    public static *** d(...);
    public static *** i(...);
}

# Keep setting classes for SettingsSaver
-keep class com.huanchengfly.tieba.post.ui.models.settings.* { *; }

# Keep navigation destination
-keep public class * extends com.huanchengfly.tieba.post.ui.page.Destination

# WebView
-keepclassmembers class * extends android.webkit.WebViewClient {
    public void *(android.webkit.WebView, java.lang.String, android.graphics.Bitmap);
    public boolean *(android.webkit.WebView, java.lang.String);
}
-keepclassmembers class * extends android.webkit.WebViewClient {
    public void *(android.webkit.WebView, java.lang.String);
}

-keep class com.huanchengfly.tieba.post.models.** { *; }
-keep class com.huanchengfly.tieba.post.api.models.** { *; }

-keep class * implements com.google.gson.JsonDeserializer {
    *;
}

# uCrop
-dontwarn com.yalantis.ucrop**
-keep class com.yalantis.ucrop** { *; }
-keep interface com.yalantis.ucrop** { *; }

# kotlin
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.**
-keepclassmembers class **$WhenMappings {
    <fields>;
}
-assumenosideeffects class kotlin.jvm.internal.Intrinsics {
    static void checkParameterIsNotNull(java.lang.Object, java.lang.String);
}

# Keep `Companion` object fields of serializable classes.
# This avoids serializer lookup through `getDeclaredClasses` as done for named companion objects.
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}

# Keep `serializer()` on companion objects (both default and named) of serializable classes.
-if @kotlinx.serialization.Serializable class ** {
    static **$* *;
}
-keepclassmembers class <2>$<3> {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep `INSTANCE.serializer()` of serializable objects.
-if @kotlinx.serialization.Serializable class ** {
    public static ** INSTANCE;
}
-keepclassmembers class <1> {
    public static <1> INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}

# @Serializable and @Polymorphic are used at runtime for polymorphic serialization.
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault

-keep,allowobfuscation,allowshrinking class com.huanchengfly.tieba.post.api.retrofit.ApiResult
-keep,allowobfuscation,allowshrinking class * extends com.huanchengfly.tieba.post.api.retrofit.ApiResult

# Retain generic signatures of TypeToken and its subclasses with R8 version 3.0 and higher.
-keep,allowobfuscation,allowshrinking class com.google.gson.reflect.TypeToken
-keep,allowobfuscation,allowshrinking class * extends com.google.gson.reflect.TypeToken

-keepclassmembers,allowobfuscation class * {
 @com.google.gson.annotations.SerializedName <fields>;
}

# ITGSA SharedView Kit（一镜到底）：ROM 侧按类名/签名回调，不能被混淆或优化掉。
# 与 AAR 自带的 consumer 规则一致——files() 方式引入不保证合并，这里双保险。
-keeppackagenames com.itgsa.animation.sharedview.**
-keep public class com.itgsa.animation.sharedview.ViewAnimationManager { public *; }
-keep public class com.itgsa.animation.sharedview.ViewAnimationConfig { public *; }
-keep public class com.itgsa.animation.sharedview.ViewAnimationExtras { public *; }
-keep public class com.itgsa.animation.sharedview.ViewAnimationType { public *; }
-keep public interface com.itgsa.animation.sharedview.ViewAnimationListener { *; }
-keep class com.itgsa.animation.sharedview.internal.stub.CommonStubProtocolDelegate {
    public <init>();
}
-keep class com.itgsa.animation.sharedview.internal.stub.CommonStubProtocolDelegate$CommonListenerAdapter {
    public void onAnimationStart(int);
    public void onAnimationCancel(int);
    public void onAnimationEnd(int);
}
-dontwarn com.androidex.animation.sharedview.**
-keep class com.androidex.animation.sharedview.** { *; }