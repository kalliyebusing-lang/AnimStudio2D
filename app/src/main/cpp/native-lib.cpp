#include <jni.h>
#include <string>
#include <vector>

struct Point { float x, y; };
std::vector<Point> currentStroke;

extern "C" JNIEXPORT void JNICALL
Java_com_animstudio_DrawingView_addPoint(JNIEnv* env, jobject /* this */, jfloat x, jfloat y) {
    currentStroke.push_back({x, y});
}

extern "C" JNIEXPORT void JNICALL
Java_com_animstudio_DrawingView_clearCanvas(JNIEnv* env, jobject /* this */) {
    currentStroke.clear();
}

extern "C" JNIEXPORT jfloatArray JNICALL
Java_com_animstudio_DrawingView_getPoints(JNIEnv* env, jobject /* this */) {
    jfloatArray result = env->NewFloatArray(currentStroke.size() * 2);
    std::vector<float> flatPoints;
    for (const auto& p : currentStroke) {
        flatPoints.push_back(p.x);
        flatPoints.push_back(p.y);
    }
    env->SetFloatArrayRegion(result, 0, flatPoints.size(), flatPoints.data());
    return result;
}