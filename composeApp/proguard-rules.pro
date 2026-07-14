# SLF4J ignores for release minification
-dontwarn org.slf4j.**

# Preserve the line number information for debugging stack traces
-keepattributes SourceFile,LineNumberTable

# Hide the original source file name (optional, but standard for obfuscation)
-renamesourcefileattribute SourceFile
