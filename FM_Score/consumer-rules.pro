# Keep the native synth class and its native methods un-renamed so the JNI symbols
# (Java_io_github_florinmuscalu_fmscore_FM_1Synth_*) still resolve after R8 minification in release builds.
-keepclasseswithmembernames,includedescriptorclasses class io.github.florinmuscalu.fmscore.FM_Synth {
    native <methods>;
}
