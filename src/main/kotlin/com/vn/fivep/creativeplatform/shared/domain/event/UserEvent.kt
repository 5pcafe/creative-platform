package com.vn.fivep.creativeplatform.shared.domain.event

import org.jmolecules.event.types.DomainEvent
import java.time.Instant
import java.util.UUID

interface UserEvent: DomainEvent {
    val userId: UUID
    val occurredAt: Instant
}