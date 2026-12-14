package com.example.studentmanager.data

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class StudentViewModel : ViewModel() {

    private val initialStudents = listOf(
        Student(studentNumber = "2021001", fullName = "Budi Santoso", studyProgram = "Informatika"),
        Student(studentNumber = "2021002", fullName = "Siti Aminah", studyProgram = "Sistem Informasi"),
        Student(studentNumber = "2021003", fullName = "Andi Wijaya", studyProgram = "Desain Komunikasi Visual")
    )

    private val _studentList = MutableStateFlow(initialStudents)
    val studentList: StateFlow<List<Student>> = _studentList.asStateFlow()

    private val _keyword = MutableStateFlow("")
    val keyword: StateFlow<String> = _keyword.asStateFlow()

    private val flowScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val visibleStudents: StateFlow<List<Student>> = combine(_studentList, _keyword) { currentList, currentKeyword ->
        if (currentKeyword.isBlank()) {
            currentList
        } else {
            currentList.filter {
                it.fullName.contains(currentKeyword, ignoreCase = true) ||
                    it.studentNumber.contains(currentKeyword, ignoreCase = true) ||
                    it.studyProgram.contains(currentKeyword, ignoreCase = true)
            }
        }
    }.stateIn(flowScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000), initialStudents)

    fun onSearchQueryChange(text: String) {
        _keyword.value = text
    }

    fun getStudentById(uid: String): Student? = _studentList.value.find { it.uid == uid }

    fun addStudent(studentNumber: String, fullName: String, studyProgram: String) {
        _studentList.value = _studentList.value + Student(
            studentNumber = studentNumber,
            fullName = fullName,
            studyProgram = studyProgram
        )
    }

    fun updateStudent(uid: String, studentNumber: String, fullName: String, studyProgram: String) {
        _studentList.value = _studentList.value.map {
            if (it.uid == uid) {
                it.copy(studentNumber = studentNumber, fullName = fullName, studyProgram = studyProgram)
            } else {
                it
            }
        }
    }

    fun deleteStudent(uid: String) {
        _studentList.value = _studentList.value.filterNot { it.uid == uid }
    }

    fun refresh() {
        _keyword.value = ""
    }
}
