package com.example.upscmate.ui.screens.admin

import timber.log.Timber
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.theme.UPSCMateTheme
import com.example.upscmate.util.syllabus.SyllabusFormatConverter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import timber.log.Timber

/**
 * Activity for converting syllabus data between formats.
 * Currently a placeholder with minimal implementation.
 */
class SyllabusConverterActivity : ComponentActivity() {
    
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            var isConverting by remember { mutableStateOf(false) }
            
            UPSCMateTheme {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Syllabus Converter") },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back"
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                titleContentColor = ThemeConfig.AppColors.study,
                                navigationIconContentColor = ThemeConfig.AppColors.study
                            )
                        )
                    }
                ) { paddingValues ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Syllabus Format Converter",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "This tool converts legacy syllabus format to the new attribute-based format.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        if (isConverting) {
                            CircularProgressIndicator(color = ThemeConfig.AppColors.study)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Converting syllabus format...")
                        } else {
                            Button(
                                onClick = { 
                                    isConverting = true
                                    convertSyllabusFormat(
                                        onFinished = { isConverting = false }
                                    )
                                }
                            ) {
                                Text("Start Conversion")
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Button(
                                onClick = { finish() }
                            ) {
                                Text("Return to Admin Tools")
                            }
                        }
                    }
                }
            }
        }
    }
    
    private fun convertSyllabusFormat(onFinished: () -> Unit = {}) {
        lifecycleScope.launch {
            try {
                // Convert a real syllabus file from the assets directory
                val result = withContext(Dispatchers.IO) {
                    val inputFile = "syllabus/preliminary/geography_syllabus.json"
                    val outputFile = "converted/geography_syllabus_new.json"
                    val outputDir = File(filesDir, "converted")
                    if (!outputDir.exists()) {
                        outputDir.mkdir()
                    }
                    SyllabusFormatConverter.convertSyllabusFile(
                        this@SyllabusConverterActivity,
                        inputFile,
                        outputFile
                    )
                }
                
                if (result) {
                    // Show success message with file information
                    val outputFile = File(filesDir, "converted/geography_syllabus_new.json")
                    val fileInfo = if (outputFile.exists()) {
                        "File saved at: ${outputFile.absolutePath} (${outputFile.length()} bytes)"
                    } else {
                        "Conversion reported success but file not found"
                    }
                    
                    Toast.makeText(
                        this@SyllabusConverterActivity,
                        "Syllabus conversion completed successfully",
                        Toast.LENGTH_LONG
                    ).show()
                    
                    // Log more detailed information for debugging
                    Timber.tag("SyllabusConverter").d(fileInfo)
                } else {
                    Toast.makeText(
                        this@SyllabusConverterActivity,
                        "Syllabus conversion failed. Check logs for details.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Timber.tag("SyllabusConverter").e("Error during conversion", e)
                Timber.tag("SyllabusConverter").e(e, "Error during conversion")
                Toast.makeText(
                    this@SyllabusConverterActivity,
                    "Error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                onFinished()
                // Don't immediately finish to allow seeing the result
                // delay finish by 2 seconds to show the result
                lifecycleScope.launch {
                    kotlinx.coroutines.delay(2000)
                    finish()
                }
            }
        }
    }
}