package com.assignmentshub.app.data

/**
 * Sample data. Replace the example.com URLs with your real file links,
 * or later load this from a server / Firebase instead of hard-coding it.
 */
object Catalog {
    private fun files(code: String, slug: String) = listOf(
        AssignmentFile(
            id = "$slug-theory", subjectCode = code, kind = "Theory",
            title = "Theory Assignment", fileName = "$slug-theory-answers.pdf",
            sizeLabel = "PDF · 2.4 MB", url = "https://example.com/files/$slug-theory-answers.pdf",
        ),
        AssignmentFile(
            id = "$slug-practical", subjectCode = code, kind = "Practical",
            title = "Practical Exercises", fileName = "$slug-practical-answers.pdf",
            sizeLabel = "PDF · 1.8 MB", url = "https://example.com/files/$slug-practical-answers.pdf",
        ),
    )

    private val dece = Course(
        code = "DECE",
        name = "Diploma in Early Childhood Care and Education",
        subjects = listOf(
            Subject("DECE-01", "Organizing Child Care Services", 8, files("DECE-01", "dece01")),
            Subject("DECE-02", "Child Health and Nutrition", 8, files("DECE-02", "dece02")),
            Subject("DECE-03", "Services and Programmes for Children", 8, files("DECE-03", "dece03")),
            // Project report / internship file: no assignment to download.
            Subject("DECE-04", "Project Work: Working with Young Children in a Child Care Setting", 8, emptyList()),
        ),
    )

    private fun course(code: String, name: String) = Course(code, name, emptyList())

    val institutes: List<Institute> = listOf(
        Institute("ignou", "IGNOU", "Indira Gandhi National Open University", listOf(dece)),
        Institute(
            "osou", "OSOU", "Odisha State Open University",
            listOf(
                course("BA", "Bachelor of Arts"),
                course("B.Com", "Bachelor of Commerce"),
                course("MA", "Master of Arts"),
                course("M.Com", "Master of Commerce"),
                course("BBA", "Bachelor of Business Administration"),
            ),
        ),
    )

    fun institute(id: String) = institutes.firstOrNull { it.id == id }

    fun course(instituteId: String, code: String) =
        institute(instituteId)?.courses?.firstOrNull { it.code == code }

    /** Finds the institute, course and subject for a subject code. */
    fun locate(subjectCode: String): Triple<Institute, Course, Subject>? {
        for (i in institutes) for (c in i.courses) for (s in c.subjects) {
            if (s.code == subjectCode) return Triple(i, c, s)
        }
        return null
    }

    fun file(id: String): AssignmentFile? =
        institutes.flatMap { it.courses }.flatMap { it.subjects }.flatMap { it.files }
            .firstOrNull { it.id == id }
}
