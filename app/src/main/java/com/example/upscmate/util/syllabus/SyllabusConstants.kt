package com.example.upscmate.util.syllabus

/**
 * Central constants class for syllabus-related paths and IDs
 * to prevent duplication across the application
 */
object SyllabusConstants {
    // Base path for all syllabus files
    const val BASE_PATH = "syllabus"
    
    // Subject type directories
    const val PRELIMINARY_PATH = "$BASE_PATH/preliminary"
    const val MAINS_PATH = "$BASE_PATH/mains"
    const val OPTIONALS_PATH = "$BASE_PATH/optionals"
    
    val SUBJECT_ID_MAP: Map<String, Long> = mapOf(
        "history" to 1L,
        "geography" to 2L,
        "polity" to 3L,
        "economy" to 4L,
        "environment" to 5L,
        "science_tech" to 6L,
        "current_affairs" to 7L,
        "csat" to 8L,
        "gs_paper1" to 11L,
        "gs_paper2" to 12L,
        "gs_paper3" to 13L,
        "gs_paper4" to 14L,
        "essay" to 15L,
        "psychology_1" to 21L,
        "psychology_2" to 22L
    )
    
    // Complete list of all syllabus files
    val ALL_SYLLABUS_FILES = listOf(
        "$MAINS_PATH/gs_paper1_syllabus.json",
        "$MAINS_PATH/gs_paper2_syllabus.json",
        "$MAINS_PATH/gs_paper3_syllabus.json",
        "$MAINS_PATH/gs_paper4_syllabus.json",
        "$MAINS_PATH/essay_syllabus.json",
        "$MAINS_PATH/governance_syllabus.json",
        "$PRELIMINARY_PATH/csat_syllabus.json",
        "$PRELIMINARY_PATH/economy_syllabus.json",
        "$PRELIMINARY_PATH/environment_syllabus.json",
        "$PRELIMINARY_PATH/geography_syllabus.json",
        "$PRELIMINARY_PATH/history_syllabus.json",
        "$PRELIMINARY_PATH/polity_syllabus.json",
        "$PRELIMINARY_PATH/science_tech_syllabus.json",
        "$OPTIONALS_PATH/psychology_paper1_syllabus.json",
        "$OPTIONALS_PATH/psychology_paper2_syllabus.json"
    )
    
    // Map of subject IDs to their names for reference
    val SUBJECT_ID_TO_NAME = mapOf(
        1L to "History",
        2L to "Geography",
        3L to "Polity",
        4L to "Economy",
        5L to "Environment",
        6L to "Science & Technology",
        8L to "CSAT",
        9L to "GS Preliminary",
        11L to "GS Paper I",
        12L to "GS Paper II",
        13L to "GS Paper III",
        14L to "GS Paper IV",
        15L to "Essay",
        21L to "Psychology Paper I",
        22L to "Psychology Paper II"
    )
}