package com.vn.fivep.creativeplatform.shared.infra.persistence

import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.kotlinModule

/**
 * JSON mapper for values stored in database columns.
 *
 * Uses Jackson 2 defaults (e.g. dates written as timestamps) so rows written before the
 * Jackson 3 upgrade keep reading back, and new rows keep the same shape.
 */
fun persistenceJsonMapper(): JsonMapper =
    JsonMapper.builderWithJackson2Defaults()
        .addModule(kotlinModule())
        .build()
