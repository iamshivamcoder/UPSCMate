package com.example.upscmate

import org.junit.Test
import org.junit.Assert.assertTrue
import java.io.File

class CodeQualityTest {

    @Test
    fun testNoWildcardImports() {
        val rootDir = File("src/main/java")
        val filesWithWildcards = mutableListOf<String>()
        rootDir.walkTopDown().filter { it.extension == "kt" }.forEach { file ->
            val content = file.readText()
            if (content.contains(Regex("import .*\\.\\*"))) {
                filesWithWildcards.add(file.path)
            }
        }
        assertTrue("Files with wildcard imports found:\n${filesWithWildcards.joinToString("\n")}", filesWithWildcards.isEmpty())
    }

    @Test
    fun testNoForceUnwrap() {
        val rootDir = File("src/main/java")
        val filesWithForceUnwrap = mutableListOf<String>()
        rootDir.walkTopDown().filter { it.extension == "kt" }.forEach { file ->
            val lines = file.readLines()
            lines.forEachIndexed { index, line ->
                // Basic check, might have false positives in strings/comments, but good enough for now
                if (line.contains("!!") && !line.trim().startsWith("//")) {
                    filesWithForceUnwrap.add("${file.path}:${index + 1}: $line")
                }
            }
        }
        assertTrue("Files with force unwraps (!!) found:\n${filesWithForceUnwrap.joinToString("\n")}", filesWithForceUnwrap.isEmpty())
    }

    @Test
    fun testNoAndroidLog() {
        val rootDir = File("src/main/java")
        val filesWithLog = mutableListOf<String>()
        rootDir.walkTopDown().filter { it.extension == "kt" }.forEach { file ->
            val content = file.readText()
            if (content.contains("android.util.Log") || content.contains("Log.d(") || content.contains("Log.e(") || content.contains("Log.i(") || content.contains("Log.v(") || content.contains("Log.w(")) {
                filesWithLog.add(file.path)
            }
        }
        assertTrue("Files using android.util.Log found (Use Timber instead):\n${filesWithLog.joinToString("\n")}", filesWithLog.isEmpty())
    }

    @Test
    fun testNoPrintStackTrace() {
        val rootDir = File("src/main/java")
        val filesWithPrintStackTrace = mutableListOf<String>()
        rootDir.walkTopDown().filter { it.extension == "kt" }.forEach { file ->
            val content = file.readText()
            if (content.contains(".printStackTrace()")) {
                filesWithPrintStackTrace.add(file.path)
            }
        }
        assertTrue("Files using printStackTrace() found (Use Timber instead):\n${filesWithPrintStackTrace.joinToString("\n")}", filesWithPrintStackTrace.isEmpty())
    }
}
