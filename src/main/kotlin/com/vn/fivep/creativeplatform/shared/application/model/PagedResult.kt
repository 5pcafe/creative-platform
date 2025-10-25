package com.vn.fivep.creativeplatform.shared.application.model

data class PagedResult<T>(
    val items: List<T>,
    val total: Long,
    val page: Int,
    val size: Int
)
