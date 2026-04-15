package com.example.upscmate

import org.junit.Test
import org.junit.Assert.*
import java.io.File

class CodeQualityTest {
    @Test
    fun testNoWildcardImports() {
        val rootDir = File("src/main/java")
        if (!rootDir.exists()) return // skip if not run from app dir
        val files = rootDir.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()

        val errors = mutableListOf<String>()
        for (file in files) {
            val lines = file.readLines()
            for ((index, line) in lines.withIndex()) {
                if (line.matches(Regex("^import\\s+[a-zA-Z0-9_.]+\\.\\*$"))) {
                    errors.add("${file.relativeTo(rootDir)}:${index + 1}: Wildcard import: $line")
                }
            }
        }

        if (errors.isNotEmpty()) {
            fail("Found wildcard imports:\n${errors.joinToString("\n")}")
        }
    }

    @Test
    fun testNoForceUnwrap() {
        val rootDir = File("src/main/java")
        if (!rootDir.exists()) return
        val files = rootDir.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()

        val errors = mutableListOf<String>()
        for (file in files) {
            val lines = file.readLines()
            for ((index, line) in lines.withIndex()) {
                if (line.contains("!!") && !line.contains("//") && !line.contains("*")) {
                    errors.add("${file.relativeTo(rootDir)}:${index + 1}: Force unwrap: $line")
                }
            }
        }

        if (errors.isNotEmpty()) {
            fail("Found force unwraps (!!):\n${errors.joinToString("\n")}")
        }
    }

    @Test
    fun testNoAndroidUtilLog() {
        val rootDir = File("src/main/java")
        if (!rootDir.exists()) return
        val files = rootDir.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()

        val errors = mutableListOf<String>()
        for (file in files) {
            val lines = file.readLines()
            for ((index, line) in lines.withIndex()) {
                if (line.contains("android.util.Log") || line.contains("Log.d") || line.contains("Log.e") || line.contains("Log.i") || line.contains("Log.w") || line.contains("Log.v")) {
                    if (!line.contains("Timber") && !line.contains("TAG") && !line.contains("//") && !line.contains("Logger")) {
                       errors.add("${file.relativeTo(rootDir)}:${index + 1}: Uses android.util.Log: $line")
                    }
                }
            }
        }

        if (errors.isNotEmpty()) {
            fail("Found usages of android.util.Log:\n${errors.joinToString("\n")}")
        }
    }

    @Test
    fun testNoPrintStackTrace() {
        val rootDir = File("src/main/java")
        if (!rootDir.exists()) return
        val files = rootDir.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()

        val errors = mutableListOf<String>()
        for (file in files) {
            val lines = file.readLines()
            for ((index, line) in lines.withIndex()) {
                if (line.contains(".printStackTrace()")) {
                    errors.add("${file.relativeTo(rootDir)}:${index + 1}: Uses printStackTrace(): $line")
                }
            }
        }

        if (errors.isNotEmpty()) {
            fail("Found usages of printStackTrace():\n${errors.joinToString("\n")}")
        }
    }
}
