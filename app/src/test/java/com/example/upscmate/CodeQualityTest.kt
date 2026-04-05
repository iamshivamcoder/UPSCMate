package com.example.upscmate

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths

class CodeQualityTest {

    @Test
    fun testNoWildcardImports() {
        val rootDir = File("src/main/java/com/example/upscmate")
        var hasViolations = false
        val violations = mutableListOf<String>()

        rootDir.walkTopDown().filter { it.extension == "kt" }.forEach { file ->
            val lines = file.readLines()
            lines.forEachIndexed { index, line ->
                if (line.matches(Regex("^\\s*import\\s+.*\\.\\*\\s*$"))) {
                    hasViolations = true
                    violations.add("${file.path}:${index + 1}: $line")
                }
            }
        }

        assertTrue("Found wildcard imports:\n${violations.joinToString("\n")}", !hasViolations)
    }

    @Test
    fun testNoForceUnwraps() {
        val rootDir = File("src/main/java/com/example/upscmate")
        var hasViolations = false
        val violations = mutableListOf<String>()

        rootDir.walkTopDown().filter { it.extension == "kt" }.forEach { file ->
            val lines = file.readLines()
            lines.forEachIndexed { index, line ->
                // Basic check for !! not inside string literals or comments
                // This regex isn't perfect for all cases but should catch the obvious ones
                val codeLine = line.substringBefore("//").trim()
                if (codeLine.contains("!!") && !codeLine.contains("\"!!\"")) {
                    hasViolations = true
                    violations.add("${file.path}:${index + 1}: $line")
                }
            }
        }

        assertTrue("Found force unwraps (!!):\n${violations.joinToString("\n")}", !hasViolations)
    }

    @Test
    fun testNoAndroidUtilLog() {
        val rootDir = File("src/main/java/com/example/upscmate")
        var hasViolations = false
        val violations = mutableListOf<String>()

        rootDir.walkTopDown().filter { it.extension == "kt" }.forEach { file ->
            val lines = file.readLines()
            lines.forEachIndexed { index, line ->
                val codeLine = line.substringBefore("//").trim()
                if (codeLine.contains("android.util.Log") || codeLine.contains("Log.d(") || codeLine.contains("Log.e(") || codeLine.contains("Log.i(") || codeLine.contains("Log.v(") || codeLine.contains("Log.w(")) {
                    // Ignore if it's importing Log to remove it or if it's already using Timber
                    if (codeLine.contains("android.util.Log") || (line.contains("Log.") && !line.startsWith("import "))) {
                        hasViolations = true
                        violations.add("${file.path}:${index + 1}: $line")
                    }
                }
            }
        }

        assertTrue("Found android.util.Log usage:\n${violations.joinToString("\n")}", !hasViolations)
    }

    @Test
    fun testNoPrintStackTrace() {
        val rootDir = File("src/main/java/com/example/upscmate")
        var hasViolations = false
        val violations = mutableListOf<String>()

        rootDir.walkTopDown().filter { it.extension == "kt" }.forEach { file ->
            val lines = file.readLines()
            lines.forEachIndexed { index, line ->
                val codeLine = line.substringBefore("//").trim()
                if (codeLine.contains(".printStackTrace()")) {
                    hasViolations = true
                    violations.add("${file.path}:${index + 1}: $line")
                }
            }
        }

        assertTrue("Found .printStackTrace() usage:\n${violations.joinToString("\n")}", !hasViolations)
    }
}
