package com.example.upscmate.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Professional typography system for UPSCMate app
 * 
 * This typography system uses system fonts with carefully crafted
 * size, weight, and spacing to provide a premium, professional look
 * that's optimized for readability and visual hierarchy.
 */

// Define our professional typography system
val UPSCMateTypography = Typography(
   // Display styles - for largest headlines, used sparingly
   displayLarge = TextStyle(
       fontWeight = FontWeight.Light,
       fontSize = 57.sp,
       lineHeight = 64.sp,
       letterSpacing = (-0.25).sp
   ),
   displayMedium = TextStyle(
       fontWeight = FontWeight.Light,
       fontSize = 45.sp,
       lineHeight = 52.sp,
       letterSpacing = 0.sp
   ),
   displaySmall = TextStyle(
       fontWeight = FontWeight.Normal,
       fontSize = 36.sp,
       lineHeight = 44.sp,
       letterSpacing = 0.sp
   ),
   
   // Headline styles - for section headers and important content
   headlineLarge = TextStyle(
       fontWeight = FontWeight.SemiBold,
       fontSize = 32.sp,
       lineHeight = 40.sp,
       letterSpacing = 0.sp
   ),
   headlineMedium = TextStyle(
       fontWeight = FontWeight.SemiBold,
       fontSize = 28.sp,
       lineHeight = 36.sp,
       letterSpacing = 0.sp
   ),
   headlineSmall = TextStyle(
       fontWeight = FontWeight.SemiBold,
       fontSize = 24.sp,
       lineHeight = 32.sp,
       letterSpacing = 0.sp
   ),
   
   // Title styles - for UI component headers
   titleLarge = TextStyle(
       fontWeight = FontWeight.Bold,
       fontSize = 22.sp,
       lineHeight = 28.sp,
       letterSpacing = 0.sp
   ),
   titleMedium = TextStyle(
       fontWeight = FontWeight.SemiBold,
       fontSize = 18.sp,
       lineHeight = 24.sp,
       letterSpacing = 0.1.sp
   ),
   titleSmall = TextStyle(
       fontWeight = FontWeight.Medium,
       fontSize = 16.sp,
       lineHeight = 22.sp,
       letterSpacing = 0.1.sp
   ),
   
   // Body styles - for most text content
   bodyLarge = TextStyle(
       fontWeight = FontWeight.Normal,
       fontSize = 16.sp,
       lineHeight = 24.sp,
       letterSpacing = 0.5.sp
   ),
   bodyMedium = TextStyle(
       fontWeight = FontWeight.Normal,
       fontSize = 14.sp,
       lineHeight = 20.sp,
       letterSpacing = 0.25.sp
   ),
   bodySmall = TextStyle(
       fontWeight = FontWeight.Normal,
       fontSize = 12.sp,
       lineHeight = 16.sp,
       letterSpacing = 0.4.sp
   ),
   
   // Label styles - for buttons, chips, and other interactive elements
   labelLarge = TextStyle(
       fontWeight = FontWeight.Medium,
       fontSize = 14.sp,
       lineHeight = 20.sp,
       letterSpacing = 0.1.sp
   ),
   labelMedium = TextStyle(
       fontWeight = FontWeight.Medium,
       fontSize = 12.sp,
       lineHeight = 16.sp,
       letterSpacing = 0.5.sp
   ),
   labelSmall = TextStyle(
       fontWeight = FontWeight.Medium,
       fontSize = 11.sp,
       lineHeight = 16.sp,
       letterSpacing = 0.5.sp
   )
)

// Additional custom text styles for UPSC-specific content
object UPSCMateTextStyles {
   // For question text in exams and practice tests
   val questionText = TextStyle(
       fontWeight = FontWeight.Normal,
       fontSize = 17.sp,
       lineHeight = 26.sp,
       letterSpacing = 0.15.sp
   )
   
   // For explanations and detailed content
   val explanationText = TextStyle(
       fontWeight = FontWeight.Normal,
       fontSize = 15.sp,
       lineHeight = 24.sp,
       letterSpacing = 0.5.sp
   )
   
   // For study notes and condensed information
   val studyNoteText = TextStyle(
       fontWeight = FontWeight.Normal,
       fontSize = 14.sp,
       lineHeight = 22.sp,
       letterSpacing = 0.25.sp
   )
   
   // For flashcards
   val flashcardTitle = TextStyle(
       fontWeight = FontWeight.SemiBold,
       fontSize = 20.sp,
       lineHeight = 28.sp,
       letterSpacing = 0.sp
   )
   
   val flashcardContent = TextStyle(
       fontWeight = FontWeight.Normal,
       fontSize = 16.sp,
       lineHeight = 24.sp,
       letterSpacing = 0.5.sp
   )
}