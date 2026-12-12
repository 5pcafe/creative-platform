package com.vn.fivep.creativeplatform.partner.api.rest

import com.vn.fivep.creativeplatform.shared.application.model.PagedResult

internal fun <T, R> PagedResult<T>.mapItems(mapper: (T) -> R): PagedResult<R> =
    PagedResult(
        items = items.map(mapper),
        total = total,
        page = page,
        size = size
    )
