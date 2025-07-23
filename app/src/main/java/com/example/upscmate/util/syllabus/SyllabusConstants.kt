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
    
    // File paths for specific subjects
    val SUBJECT_FILE_MAP = mapOf(
        // Preliminary subjects
        1L to "$PRELIMINARY_PATH/history_syllabus.json",
        2L to "$PRELIMINARY_PATH/geography_syllabus.json",
        3L to "$PRELIMINARY_PATH/polity_syllabus.json",
        4L to "$PRELIMINARY_PATH/economy_syllabus.json",
        5L to "$PRELIMINARY_PATH/environment_syllabus.json",
        6L to "$PRELIMINARY_PATH/science_tech_syllabus.json",
        8L to "$PRELIMINARY_PATH/csat_syllabus.json",
        9L to "$PRELIMINARY_PATH/prelims_gs_syllabus.json",
        
        // Mains subjects
        11L to "$MAINS_PATH/gs_paper1_syllabus.json",
        12L to "$MAINS_PATH/gs_paper2_syllabus.json",
        13L to "$MAINS_PATH/gs_paper3_syllabus.json",
        14L to "$MAINS_PATH/gs_paper4_syllabus.json",
        15L to "$MAINS_PATH/essay_syllabus.json",
        
        // Optional subjects
        21L to "$OPTIONALS_PATH/psychology_paper1_syllabus.json",
        22L to "$OPTIONALS_PATH/psychology_paper2_syllabus.json"
    )
    
    // Complete list of all syllabus files
    val ALL_SYLLABUS_FILES = listOf(
        // Use references from the map to avoid duplication
        SUBJECT_FILE_MAP[1L]!!,
        SUBJECT_FILE_MAP[2L]!!,
        SUBJECT_FILE_MAP[3L]!!,
        SUBJECT_FILE_MAP[4L]!!,
        SUBJECT_FILE_MAP[5L]!!,
        SUBJECT_FILE_MAP[6L]!!,
        SUBJECT_FILE_MAP[8L]!!,
        SUBJECT_FILE_MAP[9L]!!,
        SUBJECT_FILE_MAP[11L]!!,
        SUBJECT_FILE_MAP[12L]!!,
        SUBJECT_FILE_MAP[13L]!!,
        SUBJECT_FILE_MAP[14L]!!,
        SUBJECT_FILE_MAP[15L]!!,
        SUBJECT_FILE_MAP[21L]!!,
        SUBJECT_FILE_MAP[22L]!!,
        "$BASE_PATH/governance_syllabus.json", // Additional files not tied to specific subjects
        "$OPTIONALS_PATH/optional_subjects_syllabus.json"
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