package com.example.upscmate.ui.components.accessibility

/**
 * Helper object for managing accessibility content descriptions throughout the app.
 * This ensures consistency and proper context for screen readers.
 */
object Accessibility {
    object Navigation {
        fun backButton(screenName: String) = "Navigate back from $screenName screen"
        fun menuButton(screenName: String) = "Open menu for $screenName"
        fun tabButton(tabName: String) = "Switch to $tabName tab"
        fun navigationItem(itemName: String) = "Navigate to $itemName"
    }

    object Actions {
        fun expand(itemName: String) = "Expand $itemName"
        fun collapse(itemName: String) = "Collapse $itemName"
        fun select(itemName: String) = "Select $itemName"
        fun download(itemName: String) = "Download $itemName"
        fun delete(itemName: String) = "Delete $itemName"
        fun edit(itemName: String) = "Edit $itemName"
        fun share(itemName: String) = "Share $itemName"
        fun start(itemName: String) = "Start $itemName"
        fun stop(itemName: String) = "Stop $itemName"
        fun pause(itemName: String) = "Pause $itemName"
        fun resume(itemName: String) = "Resume $itemName"
    }

    object Study {
        fun timerStatus(minutes: Int, isBreak: Boolean) = 
            "${if (isBreak) "Break" else "Focus"} timer set for $minutes minutes"
        fun flashcard(side: String) = "Flashcard $side side"
        fun studyProgress(completed: Int, total: Int) = 
            "Study progress: $completed out of $total completed"
        fun revisionDue(topic: String, daysAgo: Int) = 
            "Revision due for $topic, last revised $daysAgo days ago"
    }

    object Profile {
        const val PROFILE_PICTURE = "Profile picture"
        fun settingsItem(settingName: String) = "Setting for $settingName"
        fun achievementItem(achievement: String) = "Achievement: $achievement"
        fun statisticsItem(statName: String) = "Statistics for $statName"
    }

    object Common {
        fun icon(purpose: String) = "Icon for $purpose"
        fun button(purpose: String) = "Button to $purpose"
        fun image(description: String) = "Image of $description"
        fun list(itemType: String) = "List of $itemType"
        fun section(name: String) = "Section for $name"
    }

    object Practice {
        fun questionNumber(current: Int, total: Int) = 
            "Question $current of $total"
        fun difficultyLevel(level: String) = "Difficulty level: $level"
        fun correctAnswer(isCorrect: Boolean) = 
            if (isCorrect) "Correct answer" else "Incorrect answer"
        fun score(points: Int, total: Int) = "Score: $points out of $total points"
    }

    object Syllabus {
        fun subjectProgress(subject: String, percentage: Int) = 
            "$subject progress: $percentage% complete"
        fun topicStatus(topic: String, status: String) = 
            "Topic $topic status: $status"
        fun chapterCompletion(chapter: String, completed: Boolean) = 
            "Chapter $chapter ${if (completed) "completed" else "incomplete"}"
    }
}