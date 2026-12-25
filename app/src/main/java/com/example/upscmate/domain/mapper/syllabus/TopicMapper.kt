/**
* UPSCMate App
* Module: Domain
* Feature: Syllabus
* 
* Purpose: Mapper to convert between Topic entities and domain models
* 
* Location Rule: This file must remain in domain/mapper/syllabus/
* Naming Rule: Must follow pattern {Feature}Mapper.kt
*/

package com.example.upscmate.domain.mapper.syllabus

import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.domain.model.syllabus.Topic
import java.util.Date
import javax.inject.Inject

/**
* Mapper for converting between Topic domain and entity models
*/
class TopicMapper @Inject constructor() {
   fun mapToDomain(entity: TopicEntity): Topic {
       return Topic(
           id = entity.id,
           subjectId = entity.subjectId,
           name = entity.name,
           description = entity.description,
           importance = entity.importance,
           status = entity.status,
           prelimsProgress = entity.prelimsProgress,
           mainsProgress = entity.mainsProgress,
           lastStudiedFor = entity.lastStudiedFor,
           prelimsRevisionCount = entity.prelimsRevisionCount,
           mainsRevisionCount = entity.mainsRevisionCount,
           lastStudied = entity.lastStudied?.let { Date(it) },
           createdAt = Date(entity.createdAt),
           updatedAt = Date(entity.updatedAt),
           parentId = entity.parentId,
           level = entity.level,
           contentJson = entity.contentJson,
           resourcesJson = entity.resourcesJson
       )
   }

   fun mapToEntity(domain: Topic): TopicEntity {
       return TopicEntity(
           id = domain.id,
           subjectId = domain.subjectId,
           name = domain.name,
           description = domain.description,
           importance = domain.importance,
           status = domain.status,
           prelimsProgress = domain.prelimsProgress,
           mainsProgress = domain.mainsProgress,
           lastStudiedFor = domain.lastStudiedFor,
           prelimsRevisionCount = domain.prelimsRevisionCount,
           mainsRevisionCount = domain.mainsRevisionCount,
           lastStudied = domain.lastStudied?.time,
           createdAt = domain.createdAt.time,
           updatedAt = domain.updatedAt.time,
           parentId = domain.parentId,
           level = domain.level,
           contentJson = domain.contentJson,
           resourcesJson = domain.resourcesJson
       )
   }
}