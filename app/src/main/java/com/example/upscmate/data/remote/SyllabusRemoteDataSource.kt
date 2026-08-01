package com.example.upscmate.data.remote

import com.example.upscmate.data.model.syllabus.SyllabusData
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import javax.inject.Inject

class SyllabusRemoteDataSource @Inject constructor(private val client: HttpClient) {

    suspend fun getRemoteSyllabus(): SyllabusData {
        return client.get("https://example.com/syllabus.json") {
            header("Cache-Control", "public, max-age=3600")
        }.body()
    }
}
