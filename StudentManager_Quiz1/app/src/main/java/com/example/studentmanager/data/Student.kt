package com.example.studentmanager.data

import java.util.UUID

data class Student(
    val uid: String = UUID.randomUUID().toString(),
    val studentNumber: String,
    val fullName: String,
    val studyProgram: String
)

val STUDY_PROGRAMS = listOf(
    "Informatika",
    "Sistem Informasi",
    "Teknik Komputer",
    "Desain Komunikasi Visual",
    "Manajemen",
    "Akuntansi"
)
