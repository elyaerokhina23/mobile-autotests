package ru.taskflow.app.core

import androidx.test.services.storage.TestStorage
import java.io.File

/**
 * Сохранение артефактов (скриншоты, логи, дампы иерархии).
 * Основной путь - TestStorage: после прогона AGP сам забирает файлы в
 * app/build/outputs/connected_android_test_additional_output.
 * Если сервис недоступен, пишем во внешнюю папку приложения.
 */
object Artifacts {

    fun save(fileName: String, bytes: ByteArray) {
        val path = "${TestContext.testDirectory}/$fileName"
        runCatching {
            TestStorage().openOutputFile(path).use { it.write(bytes) }
        }.onSuccess {
            TestLogger.debug("artifact saved: $path")
        }.onFailure { storageError ->
            runCatching {
                val root = Device.targetContext.getExternalFilesDir("test-artifacts")
                    ?: error("external storage unavailable")
                File(root, path).apply { parentFile?.mkdirs() }.writeBytes(bytes)
            }.onSuccess {
                TestLogger.debug("artifact saved to fallback dir: $path")
            }.onFailure {
                TestLogger.error("cannot save artifact $path (${storageError.message}; ${it.message})")
            }
        }
    }

    fun saveText(fileName: String, text: String) = save(fileName, text.toByteArray(Charsets.UTF_8))
}
