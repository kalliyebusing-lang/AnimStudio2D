#include <jni.h>
#include <string>
#include <vector>

struct Point { float x, y; };
struct Stroke {
    std::vector<Point> points;
    int color;
    float width;
};

std::vector<Stroke> strokes;
int currentStrokeColor = 0xFFFFFFFF; // Branco por padrão
float currentStrokeWidth = 8.0f;
bool isErasing = false;

extern "C" JNIEXPORT void JNICALL
Java_com_animstudio_DrawingView_startStroke(JNIEnv* env, jobject /* this */, jfloat x, jfloat y, jint color, jfloat width, jboolean eraser) {
    isErasing = eraser;
    if (!isErasing) {
        currentStrokeColor = color;
        currentStrokeWidth = width;
        Stroke newStroke;
        newStroke.color = color;
        newStroke.width = width;
        newStroke.points.push_back({x, y});
        strokes.push_back(newStroke);
    } else {
        // Lógica simples de borracha: apaga o último traço (por agora)
        if (!strokes.empty()) {
            strokes.pop_back();
        }
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_animstudio_DrawingView_addPoint(JNIEnv* env, jobject /* this */, jfloat x, jfloat y) {
    if (!isErasing && !strokes.empty()) {
        strokes.back().points.push_back({x, y});
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_animstudio_DrawingView_clearCanvas(JNIEnv* env, jobject /* this */) {
    strokes.clear();
}

extern "C" JNIEXPORT jint JNICALL
Java_com_animstudio_DrawingView_getStrokeCount(JNIEnv* env, jobject /* this */) {
    return strokes.size();
}

// Retorna os pontos de um traço específico
extern "C" JNIEXPORT jfloatArray JNICALL
Java_com_animstudio_DrawingView_getStrokePoints(JNIEnv* env, jobject /* this */, jint strokeIndex) {
    if (strokeIndex < 0 || strokeIndex >= strokes.size()) {
        return env->NewFloatArray(0);
    }
    const auto& pts = strokes[strokeIndex].points;
    jfloatArray result = env->NewFloatArray(pts.size() * 2);
    std::vector<float> flat;
    for (const auto& p : pts) {
        flat.push_back(p.x);
        flat.push_back(p.y);
    }
    env->SetFloatArrayRegion(result, 0, flat.size(), flat.data());
    return result;
}

extern "C" JNIEXPORT jint JNICALL
Java_com_animstudio_DrawingView_getStrokeColor(JNIEnv* env, jobject /* this */, jint strokeIndex) {
    if (strokeIndex < 0 || strokeIndex >= strokes.size()) return 0;
    return strokes[strokeIndex].color;
}

extern "C" JNIEXPORT jfloat JNICALL
Java_com_animstudio_DrawingView_getStrokeWidth(JNIEnv* env, jobject /* this */, jint strokeIndex) {
    if (strokeIndex < 0 || strokeIndex >= strokes.size()) return 8.0f;
    return strokes[strokeIndex].width;
}