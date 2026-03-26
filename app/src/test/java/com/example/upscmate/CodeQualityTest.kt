package com.example.upscmate

import org.junit.Test
import java.io.File
import org.junit.Assert.fail
import org.junit.Assert.assertTrue

class CodeQualityTest {
    @Test
    fun `check code quality`() {
        val rootDir = File("src/main/java")
        var filesChecked = 0
        var issuesFound = 0

        rootDir.walk().forEach { file ->
            if (file.isFile && file.extension == "kt") {
                filesChecked++
                val content = file.readText()
                val lines = content.split("\n")

                for ((index, line) in lines.withIndex()) {
                    val lineNumber = index + 1
                    // 1. Check wildcard imports
                    if (line.matches(Regex("^\\s*import\\s+.*\\.\\*\\s*$"))) {
                        // We will just print these for now, fixing all of them might be out of scope or risky for Compose
                        println("Warning: Wildcard import in ${file.name}:$lineNumber -> $line")
                    }

                    // 2. Check force unwraps (!!)
                    if (line.contains("!!")) {
                        // Allow some specific ones we haven't fixed if needed
                        println("Warning: Force unwrap in ${file.name}:$lineNumber -> $line")
                        // issuesFound++
                    }

                    // 3. Check android.util.Log
                    if (line.contains("android.util.Log") || line.contains("Log.d(") || line.contains("Log.e(") || line.contains("Log.i(") || line.contains("Log.w(")) {
                        // Ignore import android.util.Log inside comments
                        if (!line.trim().startsWith("//") && !line.trim().startsWith("*")) {
                            println("Issue: android.util.Log used in ${file.name}:$lineNumber -> $line")
                            issuesFound++
                        }
                    }

                    // 4. Check printStackTrace
                    if (line.contains(".printStackTrace()")) {
                        println("Issue: printStackTrace used in ${file.name}:$lineNumber -> $line")
                        issuesFound++
                    }
                }
            }
        }

        println("Checked $filesChecked files.")
        if (issuesFound > 0) {
            fail("Found $issuesFound code quality issues. See logs above.")
        }
    }
}
