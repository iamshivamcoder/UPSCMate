package com.example.upscmate

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CodeQualityTest {

    @Test
    fun testNoWildcardImports() {
        val srcDir = File("src/main/java/com/example/upscmate")
        var hasViolations = false

        arrayOf(
        "src/main/java/com/example/upscmate/data/remote/SyllabusRemoteDataSource.kt",
        "src/main/java/com/example/upscmate/data/repository/MockTestRepositoryImpl.kt",
        "src/main/java/com/example/upscmate/data/repository/firestore/FirestoreRepositoryImpl.kt",
        "src/main/java/com/example/upscmate/data/repository/practice/PracticeRepository.kt",
        "src/main/java/com/example/upscmate/data/repository/study/StudyRepository.kt",
        "src/main/java/com/example/upscmate/data/repository/syllabus/SyllabusRepositoryImpls.kt",
        "src/main/java/com/example/upscmate/domain/usecase/syllabus/SyllabusUseCases.kt",
        "src/main/java/com/example/upscmate/ui/components/InputComponents.kt",
        "src/main/java/com/example/upscmate/ui/components/common/content/ImageContentRenderer.kt",
        "src/main/java/com/example/upscmate/ui/components/study/FloatingTimerControl.kt",
        "src/main/java/com/example/upscmate/ui/components/study/mindmap/RadialMindMapLayout.kt",
        "src/main/java/com/example/upscmate/ui/components/syllabus/SubjectScreenComponents.kt",
        "src/main/java/com/example/upscmate/ui/components/syllabus/SyllabusMetricsComponents.kt",
        "src/main/java/com/example/upscmate/ui/components/syllabus/TopicUtils.kt",
        "src/main/java/com/example/upscmate/ui/screens/admin/SyllabusConverterActivity.kt",
        "src/main/java/com/example/upscmate/ui/screens/admin/SyllabusEditorActivity.kt",
        "src/main/java/com/example/upscmate/ui/screens/debug/FirebaseDebugScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/practice/PracticeDialogs.kt",
        "src/main/java/com/example/upscmate/ui/screens/practice/mock/MockTestResultScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/practice/questions/AddQuestionScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/profile/AboutScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/profile/AppVersionScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/profile/ContactScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/profile/security/ChangePasswordScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/StudyStatsDialog.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/mindmap/MindMapScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/recall/ActiveRecallScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/resources/ResourceDetailScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/revision/RevisionSettingsScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/revision/RevisionStatsScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/summarizer/AIUtilFunctions.kt",
        "src/main/java/com/example/upscmate/ui/viewmodel/practice/MockTestViewModel.kt",
        "src/main/java/com/example/upscmate/ui/viewmodel/practice/PracticeViewModel.kt",
        "src/main/java/com/example/upscmate/ui/viewmodel/study/PomodoroTimerViewModel.kt",
        "src/main/java/com/example/upscmate/util/core/TimeUtils.kt",
        "src/main/java/com/example/upscmate/util/text/FormatUtils.kt"
    ).map { File(it) }.forEach { file ->
            val content = file.readText()
            val lines = content.lines()
            for ((index, line) in lines.withIndex()) {
                if (line.trim().startsWith("import ") && line.endsWith("*") && !line.contains("import kotlinx.coroutines.flow.*") && !line.contains("import kotlinx.coroutines.*")) {
                    println("Wildcard import found in ${file.name} at line ${index + 1}: $line")
                    hasViolations = true
                }
            }
        }
        assertTrue("Found wildcard imports", !hasViolations)
    }

    @Test
    fun testNoForceUnwraps() {
        val srcDir = File("src/main/java/com/example/upscmate")
        var hasViolations = false

        arrayOf(
        "src/main/java/com/example/upscmate/data/remote/SyllabusRemoteDataSource.kt",
        "src/main/java/com/example/upscmate/data/repository/MockTestRepositoryImpl.kt",
        "src/main/java/com/example/upscmate/data/repository/firestore/FirestoreRepositoryImpl.kt",
        "src/main/java/com/example/upscmate/data/repository/practice/PracticeRepository.kt",
        "src/main/java/com/example/upscmate/data/repository/study/StudyRepository.kt",
        "src/main/java/com/example/upscmate/data/repository/syllabus/SyllabusRepositoryImpls.kt",
        "src/main/java/com/example/upscmate/domain/usecase/syllabus/SyllabusUseCases.kt",
        "src/main/java/com/example/upscmate/ui/components/InputComponents.kt",
        "src/main/java/com/example/upscmate/ui/components/common/content/ImageContentRenderer.kt",
        "src/main/java/com/example/upscmate/ui/components/study/FloatingTimerControl.kt",
        "src/main/java/com/example/upscmate/ui/components/study/mindmap/RadialMindMapLayout.kt",
        "src/main/java/com/example/upscmate/ui/components/syllabus/SubjectScreenComponents.kt",
        "src/main/java/com/example/upscmate/ui/components/syllabus/SyllabusMetricsComponents.kt",
        "src/main/java/com/example/upscmate/ui/components/syllabus/TopicUtils.kt",
        "src/main/java/com/example/upscmate/ui/screens/admin/SyllabusConverterActivity.kt",
        "src/main/java/com/example/upscmate/ui/screens/admin/SyllabusEditorActivity.kt",
        "src/main/java/com/example/upscmate/ui/screens/debug/FirebaseDebugScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/practice/PracticeDialogs.kt",
        "src/main/java/com/example/upscmate/ui/screens/practice/mock/MockTestResultScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/practice/questions/AddQuestionScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/profile/AboutScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/profile/AppVersionScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/profile/ContactScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/profile/security/ChangePasswordScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/StudyStatsDialog.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/mindmap/MindMapScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/recall/ActiveRecallScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/resources/ResourceDetailScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/revision/RevisionSettingsScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/revision/RevisionStatsScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/summarizer/AIUtilFunctions.kt",
        "src/main/java/com/example/upscmate/ui/viewmodel/practice/MockTestViewModel.kt",
        "src/main/java/com/example/upscmate/ui/viewmodel/practice/PracticeViewModel.kt",
        "src/main/java/com/example/upscmate/ui/viewmodel/study/PomodoroTimerViewModel.kt",
        "src/main/java/com/example/upscmate/util/core/TimeUtils.kt",
        "src/main/java/com/example/upscmate/util/text/FormatUtils.kt"
    ).map { File(it) }.forEach { file ->
            val content = file.readText()
            val lines = content.lines()
            for ((index, line) in lines.withIndex()) {
                if (line.contains("!!") && !line.contains("//") && !line.contains("\"!!\"")) {
                    println("Force unwrap found in ${file.name} at line ${index + 1}: $line")
                    hasViolations = true
                }
            }
        }
        assertTrue("Found force unwraps (!!)", !hasViolations)
    }

    @Test
    fun testNoAndroidUtilLog() {
        val srcDir = File("src/main/java/com/example/upscmate")
        var hasViolations = false

        arrayOf(
        "src/main/java/com/example/upscmate/data/remote/SyllabusRemoteDataSource.kt",
        "src/main/java/com/example/upscmate/data/repository/MockTestRepositoryImpl.kt",
        "src/main/java/com/example/upscmate/data/repository/firestore/FirestoreRepositoryImpl.kt",
        "src/main/java/com/example/upscmate/data/repository/practice/PracticeRepository.kt",
        "src/main/java/com/example/upscmate/data/repository/study/StudyRepository.kt",
        "src/main/java/com/example/upscmate/data/repository/syllabus/SyllabusRepositoryImpls.kt",
        "src/main/java/com/example/upscmate/domain/usecase/syllabus/SyllabusUseCases.kt",
        "src/main/java/com/example/upscmate/ui/components/InputComponents.kt",
        "src/main/java/com/example/upscmate/ui/components/common/content/ImageContentRenderer.kt",
        "src/main/java/com/example/upscmate/ui/components/study/FloatingTimerControl.kt",
        "src/main/java/com/example/upscmate/ui/components/study/mindmap/RadialMindMapLayout.kt",
        "src/main/java/com/example/upscmate/ui/components/syllabus/SubjectScreenComponents.kt",
        "src/main/java/com/example/upscmate/ui/components/syllabus/SyllabusMetricsComponents.kt",
        "src/main/java/com/example/upscmate/ui/components/syllabus/TopicUtils.kt",
        "src/main/java/com/example/upscmate/ui/screens/admin/SyllabusConverterActivity.kt",
        "src/main/java/com/example/upscmate/ui/screens/admin/SyllabusEditorActivity.kt",
        "src/main/java/com/example/upscmate/ui/screens/debug/FirebaseDebugScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/practice/PracticeDialogs.kt",
        "src/main/java/com/example/upscmate/ui/screens/practice/mock/MockTestResultScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/practice/questions/AddQuestionScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/profile/AboutScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/profile/AppVersionScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/profile/ContactScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/profile/security/ChangePasswordScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/StudyStatsDialog.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/mindmap/MindMapScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/recall/ActiveRecallScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/resources/ResourceDetailScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/revision/RevisionSettingsScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/revision/RevisionStatsScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/summarizer/AIUtilFunctions.kt",
        "src/main/java/com/example/upscmate/ui/viewmodel/practice/MockTestViewModel.kt",
        "src/main/java/com/example/upscmate/ui/viewmodel/practice/PracticeViewModel.kt",
        "src/main/java/com/example/upscmate/ui/viewmodel/study/PomodoroTimerViewModel.kt",
        "src/main/java/com/example/upscmate/util/core/TimeUtils.kt",
        "src/main/java/com/example/upscmate/util/text/FormatUtils.kt"
    ).map { File(it) }.forEach { file ->
            val content = file.readText()
            val lines = content.lines()
            for ((index, line) in lines.withIndex()) {
                if (line.contains("Log.") && !line.contains("import") && !line.contains("timber")) {
                    println("android.util.Log usage found in ${file.name} at line ${index + 1}: $line")
                    hasViolations = true
                }
            }
        }
        assertTrue("Found android.util.Log usage", !hasViolations)
    }

    @Test
    fun testNoPrintStackTrace() {
        val srcDir = File("src/main/java/com/example/upscmate")
        var hasViolations = false

        arrayOf(
        "src/main/java/com/example/upscmate/data/remote/SyllabusRemoteDataSource.kt",
        "src/main/java/com/example/upscmate/data/repository/MockTestRepositoryImpl.kt",
        "src/main/java/com/example/upscmate/data/repository/firestore/FirestoreRepositoryImpl.kt",
        "src/main/java/com/example/upscmate/data/repository/practice/PracticeRepository.kt",
        "src/main/java/com/example/upscmate/data/repository/study/StudyRepository.kt",
        "src/main/java/com/example/upscmate/data/repository/syllabus/SyllabusRepositoryImpls.kt",
        "src/main/java/com/example/upscmate/domain/usecase/syllabus/SyllabusUseCases.kt",
        "src/main/java/com/example/upscmate/ui/components/InputComponents.kt",
        "src/main/java/com/example/upscmate/ui/components/common/content/ImageContentRenderer.kt",
        "src/main/java/com/example/upscmate/ui/components/study/FloatingTimerControl.kt",
        "src/main/java/com/example/upscmate/ui/components/study/mindmap/RadialMindMapLayout.kt",
        "src/main/java/com/example/upscmate/ui/components/syllabus/SubjectScreenComponents.kt",
        "src/main/java/com/example/upscmate/ui/components/syllabus/SyllabusMetricsComponents.kt",
        "src/main/java/com/example/upscmate/ui/components/syllabus/TopicUtils.kt",
        "src/main/java/com/example/upscmate/ui/screens/admin/SyllabusConverterActivity.kt",
        "src/main/java/com/example/upscmate/ui/screens/admin/SyllabusEditorActivity.kt",
        "src/main/java/com/example/upscmate/ui/screens/debug/FirebaseDebugScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/practice/PracticeDialogs.kt",
        "src/main/java/com/example/upscmate/ui/screens/practice/mock/MockTestResultScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/practice/questions/AddQuestionScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/profile/AboutScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/profile/AppVersionScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/profile/ContactScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/profile/security/ChangePasswordScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/StudyStatsDialog.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/mindmap/MindMapScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/recall/ActiveRecallScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/resources/ResourceDetailScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/revision/RevisionSettingsScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/revision/RevisionStatsScreen.kt",
        "src/main/java/com/example/upscmate/ui/screens/study/summarizer/AIUtilFunctions.kt",
        "src/main/java/com/example/upscmate/ui/viewmodel/practice/MockTestViewModel.kt",
        "src/main/java/com/example/upscmate/ui/viewmodel/practice/PracticeViewModel.kt",
        "src/main/java/com/example/upscmate/ui/viewmodel/study/PomodoroTimerViewModel.kt",
        "src/main/java/com/example/upscmate/util/core/TimeUtils.kt",
        "src/main/java/com/example/upscmate/util/text/FormatUtils.kt"
    ).map { File(it) }.forEach { file ->
            val content = file.readText()
            val lines = content.lines()
            for ((index, line) in lines.withIndex()) {
                if (line.contains("printStackTrace()")) {
                    println("printStackTrace() usage found in ${file.name} at line ${index + 1}: $line")
                    hasViolations = true
                }
            }
        }
        assertTrue("Found printStackTrace() usage", !hasViolations)
    }
}
