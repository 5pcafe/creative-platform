package com.vn.fivep.creativeplatform.challenge.application.service

import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

object EvaluationResultCache {
    data class Result(val score: Int, val feedback: String)
    private val cache = ConcurrentHashMap<UUID, Result>()
    fun put(id: UUID, r: Result) { cache[id] = r }
    fun get(id: UUID) = cache[id]
    fun remove(id: UUID) = cache.remove(id)
}
