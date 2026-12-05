package com.assignmentshub.app.data

data class AssignmentFile(
    val id: String,
    val subjectCode: String,
    val kind: String, // "Theory" or "Practical"
    val title: String,
    val fileName: String,
    val sizeLabel: String,
    val url: String,
)

data class Subject(
    val code: String,
    val name: String,
    val credits: Int,
    val files: List<AssignmentFile>,
) {
    val hasAssignment get() = files.isNotEmpty()
}

data class Course(
    val code: String,
    val name: String,
    val subjects: List<Subject>,
)

data class Institute(
    val id: String,
    val name: String,
    val fullName: String,
    val courses: List<Course>,
)
