package com.miqueias.bis.analysis

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Extrai quadros de um vídeo da galeria e corre o Pose Landmarker neles.
 *
 * Tudo no aparelho: o modelo `pose_landmarker_lite.task` (MediaPipe, oficial)
 * vai embutido no APK em `assets/` e nenhum quadro sai do telemóvel.
 *
 * Limites honestos desta v1:
 * - vídeos até 30 s (mais do que isso é rejeitado, para não aquecer o aparelho
 *   nem demorar vários minutos);
 * - ~10 quadros por segundo (suficiente para medir tempos de descida/subida
 *   com resolução de 0,1 s; não é análise quadro a quadro a 30/60 fps);
 * - 1 pessoa por vídeo, de preferência filmada de lado, com o corpo inteiro.
 */
class VideoPoseAnalyzer(private val context: Context) {

    companion object {
        const val MODEL_ASSET_PATH = "pose_landmarker_lite.task"
        const val MAX_DURATION_MS = 30_000L
        const val FRAME_INTERVAL_MS = 100L // ~10 fps
        const val MAX_FRAME_WIDTH_PX = 640
    }

    class VideoTooLongException(durationSeconds: Long) :
        IllegalArgumentException("Vídeo com ${durationSeconds}s — o limite é 30 s. Grave um vídeo mais curto, só com as repetições.")

    class NoFramesException :
        IllegalStateException("Não foi possível extrair quadros deste vídeo. Tente outro ficheiro de vídeo.")

    /**
     * Analisa o vídeo e devolve o relatório. [onProgress] recebe
     * (quadros processados, quadros totais) para a barra de progresso.
     * Corre em Dispatchers.Default; pode demorar dezenas de segundos.
     */
    suspend fun analyze(
        exercise: AnalyzedExercise,
        videoUri: Uri,
        onProgress: (processed: Int, total: Int) -> Unit = { _, _ -> }
    ): VideoAnalysisResult = withContext(Dispatchers.Default) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, videoUri)
            val durationMs = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_DURATION
            )?.toLongOrNull() ?: 0L
            if (durationMs <= 0L) throw NoFramesException()
            if (durationMs > MAX_DURATION_MS) throw VideoTooLongException(durationMs / 1000)

            val totalFrames = (durationMs / FRAME_INTERVAL_MS).toInt().coerceAtLeast(1)
            val landmarker = createLandmarker()
            try {
                val frames = mutableListOf<PoseFrame>()
                var timestampMs = 0L
                var processed = 0
                while (timestampMs < durationMs) {
                    val bitmap = retriever.getFrameAtTime(
                        timestampMs * 1000, // getFrameAtTime usa microssegundos
                        MediaMetadataRetriever.OPTION_CLOSEST
                    )?.let { downscale(it) }
                    if (bitmap != null) {
                        try {
                            val mpImage = BitmapImageBuilder(bitmap).build()
                            val result = landmarker.detectForVideo(mpImage, timestampMs)
                            val points = result.landmarks().firstOrNull()?.map { landmark ->
                                // O modelo devolve sempre 33 pontos quando deteta uma pessoa;
                                // coordenadas fora de 0..1 indicam ponto não estimado.
                                PosePoint(landmark.x(), landmark.y())
                            } ?: List(33) { null }
                            frames.add(PoseFrame(timestampMs, points))
                        } catch (_: Exception) {
                            // Quadro falhou (ex.: timestamp fora de ordem) — regista sem pose.
                            frames.add(PoseFrame(timestampMs, List(33) { null }))
                        } finally {
                            bitmap.recycle()
                        }
                    } else {
                        frames.add(PoseFrame(timestampMs, List(33) { null }))
                    }
                    processed++
                    onProgress(processed, totalFrames)
                    timestampMs += FRAME_INTERVAL_MS
                }
                if (frames.isEmpty()) throw NoFramesException()
                analyzeVideoFrames(exercise, frames)
            } finally {
                landmarker.close()
            }
        } finally {
            retriever.release()
        }
    }

    private fun createLandmarker(): PoseLandmarker {
        val baseOptions = BaseOptions.builder()
            .setModelAssetPath(MODEL_ASSET_PATH)
            .build()
        val options = PoseLandmarker.PoseLandmarkerOptions.builder()
            .setBaseOptions(baseOptions)
            .setRunningMode(RunningMode.VIDEO)
            .setNumPoses(1)
            .build()
        return PoseLandmarker.createFromOptions(context, options)
    }

    /** Reduz o quadro para no máximo 640 px de largura — o modelo Lite não precisa de mais. */
    private fun downscale(bitmap: Bitmap): Bitmap {
        if (bitmap.width <= MAX_FRAME_WIDTH_PX) return bitmap
        val scale = MAX_FRAME_WIDTH_PX.toFloat() / bitmap.width
        val scaled = Bitmap.createScaledBitmap(
            bitmap,
            MAX_FRAME_WIDTH_PX,
            (bitmap.height * scale).toInt().coerceAtLeast(1),
            true
        )
        bitmap.recycle()
        return scaled
    }
}
