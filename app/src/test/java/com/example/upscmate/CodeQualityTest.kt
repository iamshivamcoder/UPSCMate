package com.example.upscmate

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths
import kotlin.streams.toList

class CodeQualityTest {

    @Test
    fun checkCodeQualityIssues() {
        val rootPath = Paths.get("../app/src/main/java")
        // If run from a different directory (e.g. app module), we check which exists
        val actualPath = if (Files.exists(rootPath)) {
            rootPath
        } else {
            Paths.get("src/main/java")
        }

        val allKotlinFiles = Files.walk(actualPath)
            .filter { Files.isRegularFile(it) }
            .filter { it.toString().endsWith(".kt") }
            .toList()

        val violations = mutableListOf<String>()

        allKotlinFiles.forEach { path ->
            val file = path.toFile()
            val content = file.readText()
            val lines = content.split("\n")

            lines.forEachIndexed { index, line ->
                val lineNum = index + 1

                // 1. Check for wildcard imports
                if (line.matches(Regex("^\\s*import\\s+[\\w\\.]+\\.\\*\\s*$"))) {
                    violations.add("File ${file.name} (Line $lineNum): Contains wildcard import -> ${line.trim()}")
                }

                // 2. Check for force unwraps (!!)
                if (line.contains("!!") && !line.contains("!==") && !line.trim().startsWith("//")) {
                    violations.add("File ${file.name} (Line $lineNum): Contains force unwrap (!!) -> ${line.trim()}")
                }

                // 3. Check for android.util.Log usage
                if ((line.contains("android.util.Log") || line.contains("Log.d(") || line.contains("Log.e(") || line.contains("Log.i(") || line.contains("Log.w(") || line.contains("Log.v(")) && !line.trim().startsWith("//")) {
                    // It's possible some legitimate files have "Log" as a variable name, but standard usage "Log.x(" is caught.
                    if (!content.contains("import android.util.Log")) {
                       // Skip if android.util.Log is not imported and it's not a fully qualified call, to avoid false positives with Math.log, etc.
                       if(line.contains("android.util.Log")) {
                           violations.add("File ${file.name} (Line $lineNum): Uses android.util.Log -> ${line.trim()}")
                       }
                    } else {
                       violations.add("File ${file.name} (Line $lineNum): Uses android.util.Log -> ${line.trim()}")
                    }
                }

                // 4. Check for printStackTrace
                if (line.contains(".printStackTrace()") && !line.trim().startsWith("//")) {
                    violations.add("File ${file.name} (Line $lineNum): Uses printStackTrace() -> ${line.trim()}")
                }
            }
        }

        assertTrue(
            "Found code quality violations:\n" + violations.joinToString("\n"),
            violations.isEmpty()
        )
    }
}
