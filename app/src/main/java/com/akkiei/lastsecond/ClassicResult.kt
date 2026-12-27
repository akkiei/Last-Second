package com.akkiei.lastsecond

// Epoch day zero fell on Thursday.
internal fun monday(day: Long) = day - Math.floorMod(day + 3L, 7L)

// Stored separately from optional playtest logging. Equal scores from different runs count.
data class ClassicResult(val score: Int, val rounds: Int, val perfects: Int, val continued: Boolean) {
    fun insertInto(saved: String?, previous: ClassicResult? = null): String {
        val rows = decode(saved).toMutableList()
        // The same run may finish twice if a rewarded life was used.
        if (continued && previous != null) rows.remove(previous)
        rows.add(0, this)
        return rows.sortedByDescending { it.score }.take(10).joinToString(";") {
            "${it.score},${it.rounds},${it.perfects},${it.continued}"
        }
    }

    companion object {
        fun decode(saved: String?): List<ClassicResult> = saved.orEmpty().split(';').mapNotNull { row ->
            val fields = row.split(',')
            if (fields.size != 4) return@mapNotNull null
            val score = fields[0].toIntOrNull() ?: return@mapNotNull null
            val rounds = fields[1].toIntOrNull() ?: return@mapNotNull null
            val perfects = fields[2].toIntOrNull() ?: return@mapNotNull null
            val continued = fields[3].toBooleanStrictOrNull() ?: return@mapNotNull null
            if (score < 0 || rounds < 1 || perfects !in 0..rounds) return@mapNotNull null
            ClassicResult(score, rounds, perfects, continued)
        }.take(10)
    }
}
