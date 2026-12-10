#include <jni.h>
#include <string>
#include <vector>

struct Point { float x, y; };
struct Stroke {
    std::vector<Point> points;
    int color;
    float width;
};

struct Layer {
    std::vector<Stroke> strokes;
    bool isVisible = true;
};

// Estado Global do Motor
std::vector<Layer> layers = { Layer() }; // Começa com 1 camada
int activeLayerIndex = 0;
int currentStrokeColor = 0xFF000000; // Preto
float currentStrokeWidth = 8.0f;
bool isErasing = false;

extern "C" JNIEXPORT jint JNICALL
Java_com_animstudio_DrawingView_getLayerCount(JNIEnv* env, jobject) {
    return layers.size();
}

extern "C" JNIEXPORT void JNICALL
Java_com_animstudio_DrawingView_addLayer(JNIEnv* env, jobject) {
    layers.push_back(Layer());
    activeLayerIndex = layers.size() - 1;
}

extern "C" JNIEXPORT void JNICALL
Java_com_animstudio_DrawingView_setActiveLayer(JNIEnv* env, jobject, jint index) {
    if (index >= 0 && index < layers.size()) {
        activeLayerIndex = index;
    }
}

extern "C" JNIEXPORT jint JNICALL
Java_com_animstudio_DrawingView_getActiveLayerIndex(JNIEnv* env, jobject) {
    return activeLayerIndex;
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_animstudio_DrawingView_toggleLayerVisibility(JNIEnv* env, jobject, jint index) {
    if (index >= 0 && index < layers.size()) {
        layers[index].isVisible = !layers[index].isVisible;
        return layers[index].isVisible;
    }
    return false;
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_animstudio_DrawingView_isLayerVisible(JNIEnv* env, jobject, jint index) {
    if (index >= 0 && index < layers.size()) {
        return layers[index].isVisible;
    }
    return false;
}

extern "C" JNIEXPORT void JNICALL
Java_com_animstudio_DrawingView_startStroke(JNIEnv* env, jobject, jfloat x, jfloat y, jint color, jfloat width, jboolean eraser) {
    if (layers.empty() || !layers[activeLayerIndex].isVisible) return;
    isErasing = eraser;
    if (!isErasing) {
        currentStrokeColor = color;
        currentStrokeWidth = width;
        Stroke newStroke;
        newStroke.color = color;
        newStroke.width = width;
        newStroke.points.push_back({x, y});
        layers[activeLayerIndex].strokes.push_back(newStroke);
    } else {
        if (!layers[activeLayerIndex].strokes.empty()) {
            layers[activeLayerIndex].strokes.pop_back();
        }
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_animstudio_DrawingView_addPoint(JNIEnv* env, jobject, jfloat x, jfloat y) {
    if (layers.empty() || isErasing || !layers[activeLayerIndex].isVisible) return;
    if (!layers[activeLayerIndex].strokes.empty()) {
        layers[activeLayerIndex].strokes.back().points.push_back({x, y});
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_animstudio_DrawingView_clearCanvas(JNIEnv* env, jobject) {
    if (!layers.empty()) layers[activeLayerIndex].strokes.clear();
}

extern "C" JNIEXPORT jint JNICALL
Java_com_animstudio_DrawingView_getStrokeCount(JNIEnv* env, jobject, jint layerIndex) {
    if (layerIndex >= 0 && layerIndex < layers.size()) return layers[layerIndex].strokes.size();
    return 0;
}

extern "C" JNIEXPORT jfloatArray JNICALL
Java_com_animstudio_DrawingView_getStrokePoints(JNIEnv* env, jobject, jint layerIndex, jint strokeIndex) {
    if (layerIndex < 0 || layerIndex >= layers.size() || strokeIndex < 0 || strokeIndex >= layers[layerIndex].strokes.size()) {
        return env->NewFloatArray(0);
    }
    const auto& pts = layers[layerIndex].strokes[strokeIndex].points;
    jfloatArray result = env->NewFloatArray(pts.size() * 2);
    std::vector<float> flat;
    for (const auto& p : pts) { flat.push_back(p.x); flat.push_back(p.y); }
    env->SetFloatArrayRegion(result, 0, flat.size(), flat.data());
    return result;
}

extern "C" JNIEXPORT jint JNICALL
Java_com_animstudio_DrawingView_getStrokeColor(JNIEnv* env, jobject, jint layerIndex, jint strokeIndex) {
    if (layerIndex >= 0 && layerIndex < layers.size() && strokeIndex < layers[layerIndex].strokes.size())
        return layers[layerIndex].strokes[strokeIndex].color;
    return 0;
}

extern "C" JNIEXPORT jfloat JNICALL
Java_com_animstudio_DrawingView_getStrokeWidth(JNIEnv* env, jobject, jint layerIndex, jint strokeIndex) {
    if (layerIndex >= 0 && layerIndex < layers.size() && strokeIndex < layers[layerIndex].strokes.size())
        return layers[layerIndex].strokes[strokeIndex].width;
    return 8.0f;
}