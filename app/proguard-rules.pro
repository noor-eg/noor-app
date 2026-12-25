# Noor (نور) - R8 size optimization
-allowaccessmodification
-repackageclasses 'o'
-dontwarn kotlin.reflect.**
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
    public static int i(...);
}
