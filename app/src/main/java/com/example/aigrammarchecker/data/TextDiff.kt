package com.example.aigrammarchecker.data

sealed class DiffPart {
    abstract val text: String
    data class Same(override val text: String) : DiffPart()
    data class Added(override val text: String) : DiffPart()
    data class Removed(override val text: String) : DiffPart()
}

object TextDiff {

    private val TOKEN = Regex("\\S+|\\s+")
    private const val MAX_CELLS = 6_000_000

    fun compare(original: String, corrected: String): List<DiffPart> {
        if (original == corrected) return listOf(DiffPart.Same(original))

        val a = TOKEN.findAll(original).map { it.value }.toList()
        val b = TOKEN.findAll(corrected).map { it.value }.toList()

        if (a.size.toLong() * b.size > MAX_CELLS) {
            return listOf(DiffPart.Removed(original), DiffPart.Added(corrected))
        }

        val n = a.size; val m = b.size
        val dp = Array(n + 1) { IntArray(m + 1) }
        for (i in n - 1 downTo 0) for (j in m - 1 downTo 0) {
            dp[i][j] = if (a[i] == b[j]) dp[i + 1][j + 1] + 1
            else maxOf(dp[i + 1][j], dp[i][j + 1])
        }

        val parts = mutableListOf<DiffPart>()
        fun push(p: DiffPart) {
            val last = parts.lastOrNull()
            if (last != null && last::class == p::class) {
                parts[parts.lastIndex] = when (p) {
                    is DiffPart.Same -> DiffPart.Same(last.text + p.text)
                    is DiffPart.Added -> DiffPart.Added(last.text + p.text)
                    is DiffPart.Removed -> DiffPart.Removed(last.text + p.text)
                }
            } else parts.add(p)
        }

        var i = 0; var j = 0
        while (i < n && j < m) {
            when {
                a[i] == b[j] -> { push(DiffPart.Same(a[i])); i++; j++ }
                dp[i + 1][j] >= dp[i][j + 1] -> { push(DiffPart.Removed(a[i])); i++ }
                else -> { push(DiffPart.Added(b[j])); j++ }
            }
        }
        while (i < n) { push(DiffPart.Removed(a[i])); i++ }
        while (j < m) { push(DiffPart.Added(b[j])); j++ }
        return parts
    }



    fun editRegions(parts: List<DiffPart>): Int {
        var count = 0; var inEdit = false
        for (p in parts) {
            if (p is DiffPart.Same) inEdit = false
            else if (!inEdit) { count++; inEdit = true }
        }
        return count
    }
}