package com.example.studentmanager.ui.navigation

object Routes {
    const val SPLASH_SCREEN = "splash"
    const val LIST_SCREEN = "student_list"
    const val ADD_SCREEN = "add_student"
    const val EDIT_SCREEN = "edit_student/{uid}"

    fun editStudent(uid: String) = "edit_student/$uid"
}
buatkan file mdj biar langsung bisa di baca, buat yang rapih agar tidak terlihar seperti kerjaan GPT, sehingga terlihat seperti pekerjaan yang aku buat