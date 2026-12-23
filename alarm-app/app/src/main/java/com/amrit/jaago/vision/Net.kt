package com.amrit.jaago.vision

import android.content.Context
import org.tensorflow.lite.Interpreter
import java.io.Closeable
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel

/**
 * A small trained network out of the app's own files. It runs on the phone itself:
 * the app has no internet permission, so no picture could go anywhere.
 */
internal class Net(context: Context, name: String) : Closeable {

    // Read straight from the installed app, which is why the files are not compressed in it.
    private val file = context.assets.openFd("models/$name").use { fd ->
        FileInputStream(fd.fileDescriptor).use { it.channel.map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength) }
    }
    private val brain = Interpreter(
        file, Interpreter.Options().setNumThreads(Runtime.getRuntime().availableProcessors().coerceIn(1, 4))
    )

    fun run(input: ByteBuffer, outputs: Map<Int, ByteBuffer>) {
        input.rewind()
        outputs.values.forEach { it.rewind() }
        brain.runForMultipleInputsOutputs(arrayOf(input), outputs)
    }

    override fun close() = brain.close()
}

internal fun room(bytes: Int): ByteBuffer = ByteBuffer.allocateDirect(bytes).order(ByteOrder.nativeOrder())
