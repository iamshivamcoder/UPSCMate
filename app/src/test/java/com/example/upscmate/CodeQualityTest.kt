package com.example.upscmate

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CodeQualityTest {

    @Test
    fun checkCodeQuality() {
        val rootDir = File("src/main/java")
        val kotlinFiles = rootDir.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()

        val errors = mutableListOf<String>()

        for (file in kotlinFiles) {
            val lines = file.readLines()
            for ((index, line) in lines.withIndex()) {
                val lineNumber = index + 1
                val trimmed = line.trim()

                // Skip completely commented out lines
                if (trimmed.startsWith("//") || trimmed.startsWith("*") || trimmed.startsWith("/*")) {
                    continue
                }

                // Strip out string literals for check (a simple approximation that handles most cases)
                val lineWithoutStrings = line.replace(Regex("\".*?\""), "\"\"")
                val trimmedWithoutStrings = lineWithoutStrings.trim()

                if (trimmedWithoutStrings.startsWith("import ") && trimmedWithoutStrings.endsWith("*")) {
                    errors.add("${file.path}:$lineNumber: Wildcard import found: $line")
                }
                if (lineWithoutStrings.contains("!!")) {
                    // ignore comments after code
                    if (!lineWithoutStrings.substringBefore("//").contains("!!")) continue
                    errors.add("${file.path}:$lineNumber: Force unwrap (!!) found: $line")
                }
                if (lineWithoutStrings.contains("android.util.Log")) {
                    errors.add("${file.path}:$lineNumber: android.util.Log found: $line")
                }
                if (lineWithoutStrings.contains(".printStackTrace()")) {
                    errors.add("${file.path}:$lineNumber: printStackTrace() found: $line")
                }
            }
        }

        if (errors.isNotEmpty()) {
            println("Code quality issues found:\n" + errors.joinToString("\n"))
        }
        assertTrue("Code quality issues found:\n" + errors.joinToString("\n"), errors.isEmpty())
    }
}
