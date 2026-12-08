package vn.gdqpan.akcheck

data class Student(
    val id: Long,
    val name: String,
    val className: String,
    val shots: List<Int>
) {
    val shot1: Int? get() = shots.getOrNull(0)
    val shot2: Int? get() = shots.getOrNull(1)
    val shot3: Int? get() = shots.getOrNull(2)
    val totalFirst3: Int get() = (shot1 ?: 0) + (shot2 ?: 0) + (shot3 ?: 0)

    fun rankLabel(): String {
        if (shots.size < 3) return "Chưa đủ 3 lần"
        return when {
            totalFirst3 >= 25 -> "Giỏi"
            totalFirst3 >= 20 -> "Khá"
            totalFirst3 >= 15 -> "Đạt"
            else -> "Chưa đạt"
        }
    }
}
