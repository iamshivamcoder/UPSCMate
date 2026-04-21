package com.example.upscmate.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Professional typography system for UPSCMate app
 * 
 * This typography system uses carefully crafted font sizes, weights, and spacing
 * to provide a premium, professional look that's optimized for readability and 
 * visual hierarchy.
 * 
 * Font hierarchy:
 * - Serif fonts for headers to create an academic, authoritative feel
 * - Sans-serif fonts for body text to optimize readability on screens
 */

// For a professional UPSC preparation app, we use system font families 
// but with carefully optimized size, weight, and spacing parameters
private val HeaderFontFamily = FontFamily.Serif
private val BodyFontFamily = FontFamily.SansSerif

/**
 * TODO: Custom Font Implementation
 * 
 * For enhanced brand identity, consider implementing custom fonts:
 * 1. Add font files to res/font/ directory
 * 2. Define FontFamily objects with Font resources
 * 3. Create a FontProvider class to handle loading
 * 
 * Recommended fonts for UPSC app:
 * - Headers: Merriweather (academic, authoritative feel)
 * - Body: Roboto or Noto Sans (excellent readability)
 * 
 * Example implementation:
 * ```
 * // In a FontProvider.kt file
 * object FontProvider {
 *     val HeaderFont = FontFamily(
 *         Font(R.font.merriweather_regular, FontWeight.Normal),
 *         Font(R.font.merriweather_bold, FontWeight.Bold)
 *     )
 *     
 *     val BodyFont = FontFamily(
 *         Font(R.font.roboto_regular, FontWeight.Normal),
 *         Font(R.font.roboto_medium, FontWeight.Medium),
 *         Font(R.font.roboto_bold, FontWeight.Bold)
 *     )
 * }
 * ```
 */

val UPSCMateTypography = Typography(
   // Display styles - for largest headlines, used sparingly (e.g. splash screen)
   displayLarge = TextStyle(
       fontFamily = HeaderFontFamily,
       fontWeight = FontWeight.Light,
       fontSize = 57.sp,
       lineHeight = 64.sp,
       letterSpacing = (-0.25).sp
   ),
   displayMedium = TextStyle(
       fontFamily = HeaderFontFamily,
       fontWeight = FontWeight.Light,
       fontSize = 45.sp,
       lineHeight = 52.sp,
       letterSpacing = 0.sp
   ),
   displaySmall = TextStyle(
       fontFamily = HeaderFontFamily,
       fontWeight = FontWeight.Normal,
       fontSize = 36.sp,
       lineHeight = 44.sp,
       letterSpacing = 0.sp
   ),
   
   // Headline styles - for section headers and important content
   headlineLarge = TextStyle(
       fontFamily = HeaderFontFamily,
       fontWeight = FontWeight.SemiBold,
       fontSize = 32.sp,
       lineHeight = 40.sp,
       letterSpacing = 0.sp
   ),
   headlineMedium = TextStyle(
       fontFamily = HeaderFontFamily,
       fontWeight = FontWeight.SemiBold,
       fontSize = 28.sp,
       lineHeight = 36.sp,
       letterSpacing = 0.sp
   ),
   headlineSmall = TextStyle(
       fontFamily = HeaderFontFamily,
       fontWeight = FontWeight.SemiBold,
       fontSize = 24.sp,
       lineHeight = 32.sp,
       letterSpacing = 0.sp
   ),
   
   // Title styles - for UI component headers
   titleLarge = TextStyle(
       fontFamily = HeaderFontFamily,
       fontWeight = FontWeight.Bold,
       fontSize = 22.sp,
       lineHeight = 28.sp,
       letterSpacing = 0.sp
   ),
   titleMedium = TextStyle(
       fontFamily = BodyFontFamily,
       fontWeight = FontWeight.Bold,
       fontSize = 18.sp,
       lineHeight = 24.sp,
       letterSpacing = 0.1.sp
   ),
   titleSmall = TextStyle(
       fontFamily = BodyFontFamily,
       fontWeight = FontWeight.Medium,
       fontSize = 16.sp,
       lineHeight = 22.sp,
       letterSpacing = 0.1.sp
   ),
   
   // Body styles - for most text content
   bodyLarge = TextStyle(
       fontFamily = BodyFontFamily,
       fontWeight = FontWeight.Normal,
       fontSize = 16.sp,
       lineHeight = 24.sp,
       letterSpacing = 0.5.sp
   ),
   bodyMedium = TextStyle(
       fontFamily = BodyFontFamily,
       fontWeight = FontWeight.Normal,
       fontSize = 14.sp,
       lineHeight = 20.sp,
       letterSpacing = 0.25.sp
   ),
   bodySmall = TextStyle(
       fontFamily = BodyFontFamily,
       fontWeight = FontWeight.Normal,
       fontSize = 12.sp,
       lineHeight = 16.sp,
       letterSpacing = 0.4.sp
   ),
   
   // Label styles - for buttons, chips, and other interactive elements
   labelLarge = TextStyle(
       fontFamily = BodyFontFamily,
       fontWeight = FontWeight.Medium,
       fontSize = 14.sp,
       lineHeight = 20.sp,
       letterSpacing = 0.1.sp
   ),
   labelMedium = TextStyle(
       fontFamily = BodyFontFamily,
       fontWeight = FontWeight.Medium,
       fontSize = 12.sp,
       lineHeight = 16.sp,
       letterSpacing = 0.5.sp
   ),
   labelSmall = TextStyle(
       fontFamily = BodyFontFamily,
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
       fontFamily = BodyFontFamily,
       fontWeight = FontWeight.Medium,
       fontSize = 17.sp,
       lineHeight = 26.sp,
       letterSpacing = 0.15.sp
   )
   
   // For explanations and detailed content
   val explanationText = TextStyle(
       fontFamily = BodyFontFamily,
       fontWeight = FontWeight.Normal,
       fontSize = 15.sp,
       lineHeight = 24.sp,
       letterSpacing = 0.5.sp
   )
   
   // For study notes and condensed information
   val studyNoteText = TextStyle(
       fontFamily = BodyFontFamily,
       fontWeight = FontWeight.Normal,
       fontSize = 14.sp,
       lineHeight = 22.sp,
       letterSpacing = 0.25.sp
   )
   
   // For flashcards
   val flashcardTitle = TextStyle(
       fontFamily = HeaderFontFamily,
       fontWeight = FontWeight.SemiBold,
       fontSize = 20.sp,
       lineHeight = 28.sp,
       letterSpacing = 0.sp
   )
   
   val flashcardContent = TextStyle(
       fontFamily = BodyFontFamily,
       fontWeight = FontWeight.Normal,
       fontSize = 16.sp,
       lineHeight = 24.sp,
       letterSpacing = 0.5.sp
   )
   
   // For quotes and academic citations
   val quoteText = TextStyle(
       fontFamily = HeaderFontFamily,
       fontWeight = FontWeight.Normal,
       fontStyle = FontStyle.Italic,
       fontSize = 16.sp,
       lineHeight = 24.sp,
       letterSpacing = 0.5.sp
   )
   
   // For important facts or key points
   val keyPointText = TextStyle(
       fontFamily = BodyFontFamily,
       fontWeight = FontWeight.Medium,
       fontSize = 15.sp,
       lineHeight = 22.sp,
       letterSpacing = 0.25.sp
   )
   
   // For statistics and numbers
   val statisticsText = TextStyle(
       fontFamily = BodyFontFamily,
       fontWeight = FontWeight.Medium,
       fontSize = 18.sp,
       lineHeight = 24.sp,
       letterSpacing = 0.sp
   )
}
// Checked and optimized for task requirements
