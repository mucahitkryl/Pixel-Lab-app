package com.example.data

import com.example.model.DipChapter

object CurriculumRepository {
    val chapters: List<DipChapter> = curriculumChaptersFirstHalf + curriculumChaptersSecondHalf

    fun getChapterById(id: String): DipChapter? = chapters.firstOrNull { it.id == id }
}
