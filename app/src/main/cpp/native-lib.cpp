#include <jni.h>
#include <string>

extern "C" JNIEXPORT jstring JNICALL
Java_com_animstudio_MainActivity_stringFromJNI(JNIEnv* env, jobject /* this */) {
    std::string hello = "Motor Gráfico C++ Pronto (ThorVG virá na Fase 3)";
    return env->NewStringUTF(hello.c_str());
}