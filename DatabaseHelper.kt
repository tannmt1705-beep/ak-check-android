package vn.gdqpan.akcheck

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "ak_check.db"
        private const val DB_VERSION = 1
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE students (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                class_name TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE shots (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                student_id INTEGER NOT NULL,
                score INTEGER NOT NULL,
                created_at INTEGER NOT NULL,
                FOREIGN KEY(student_id) REFERENCES students(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )
        insertStudentInternal(db, "Nguyễn Minh Khôi", "12A1")
        insertStudentInternal(db, "Trần Thảo Vy", "12A1")
        insertStudentInternal(db, "Lê Hoàng Nam", "12A2")
    }

    private fun insertStudentInternal(db: SQLiteDatabase, name: String, className: String) {
        val cv = ContentValues().apply {
            put("name", name)
            put("class_name", className)
        }
        db.insert("students", null, cv)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS shots")
        db.execSQL("DROP TABLE IF EXISTS students")
        onCreate(db)
    }

    fun addStudent(name: String, className: String): Long {
        val cv = ContentValues().apply {
            put("name", name.trim())
            put("class_name", className.trim().uppercase())
        }
        return writableDatabase.insert("students", null, cv)
    }

    fun addShot(studentId: Long, score: Int) {
        val cv = ContentValues().apply {
            put("student_id", studentId)
            put("score", score)
            put("created_at", System.currentTimeMillis())
        }
        writableDatabase.insert("shots", null, cv)
    }

    fun resetStudentShots(studentId: Long) {
        writableDatabase.delete("shots", "student_id = ?", arrayOf(studentId.toString()))
    }

    fun deleteStudent(studentId: Long) {
        writableDatabase.delete("shots", "student_id = ?", arrayOf(studentId.toString()))
        writableDatabase.delete("students", "id = ?", arrayOf(studentId.toString()))
    }

    fun getAllStudents(): List<Student> {
        val result = mutableListOf<Student>()
        val db = readableDatabase
        db.rawQuery("SELECT id, name, class_name FROM students ORDER BY id ASC", null).use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(0)
                val name = c.getString(1)
                val cls = c.getString(2)
                val shots = mutableListOf<Int>()
                db.rawQuery(
                    "SELECT score FROM shots WHERE student_id = ? ORDER BY id ASC",
                    arrayOf(id.toString())
                ).use { sc ->
                    while (sc.moveToNext()) {
                        shots.add(sc.getInt(0))
                    }
                }
                result.add(Student(id, name, cls, shots))
            }
        }
        return result
    }
}
