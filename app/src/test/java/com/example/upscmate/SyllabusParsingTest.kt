package com.example.upscmate

import com.example.upscmate.data.model.syllabus.SyllabusData
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Test
import java.io.File

class SyllabusParsingTest {

    @Test
    fun parseGsPaper1Syllabus() {
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
        val adapter = moshi.adapter(SyllabusData::class.java)
        val json = File("src/main/assets/syllabus/mains/gs_paper1_syllabus.json").readText()
        val syllabusData = adapter.fromJson(json)
        assert(syllabusData != null)
    }
}
