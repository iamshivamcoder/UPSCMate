package com.example.upscmate.data.remote

import com.example.upscmate.data.model.syllabus.SyllabusData
import io.ktor.client.HttpClient
import io.ktor.client.statement.HttpResponse
import io.ktor.client.request.get
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.header
import javax.inject.Inject

class SyllabusRemoteDataSource @Inject constructor(private val client: HttpClient) {

    suspend fun getRemoteSyllabus(): SyllabusData {
        return client.get("https://example.com/syllabus.json").body()
    }
}
