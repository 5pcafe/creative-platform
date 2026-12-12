package com.vn.fivep.creativeplatform.partner.application.service

import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerDailyAmount
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerPointTransactionRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerStoreRepository
import com.vn.fivep.creativeplatform.rewards.domain.repository.IssuedGiftRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import org.springframework.stereotype.Service
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.util.UUID

@Service
class PartnerMetricsService(
    private val partnerPointTransactionRepository: PartnerPointTransactionRepository,
    private val partnerStoreRepository: PartnerStoreRepository,
    private val issuedGiftRepository: IssuedGiftRepository
) {

    suspend fun getMetrics(partnerId: UUID, zoneId: ZoneId = ZoneId.systemDefault()): PartnerMetrics = coroutineScope {
        val totalTransactionsDeferred = async { partnerPointTransactionRepository.countCompletedByPartner(partnerId) }
        val totalPointsDeferred = async { partnerPointTransactionRepository.sumCompletedPointsByPartner(partnerId) }
        val totalStoresDeferred = async { partnerStoreRepository.countByPartnerId(partnerId) }
        val totalRedeemedGiftDeferred = async { issuedGiftRepository.countRedeemedByPartner(partnerId) }

        val weekRange = currentWeekRange(zoneId)
        val weeklyRevenueDeferred = async {
            val rawRevenue = partnerPointTransactionRepository.sumDailyAmountByPartner(
                partnerId = partnerId,
                startInclusive = weekRange.start.atStartOfDay(zoneId).toInstant(),
                endExclusive = weekRange.endExclusive.atStartOfDay(zoneId).toInstant(),
                zoneId = zoneId
            )
            normalizeWeeklyRevenue(rawRevenue, weekRange.start, weekRange.today)
        }

        PartnerMetrics(
            totalTransactions = totalTransactionsDeferred.await(),
            totalMembershipPoints = totalPointsDeferred.await(),
            totalStores = totalStoresDeferred.await(),
            totalRedeemedGifts = totalRedeemedGiftDeferred.await(),
            weeklyRevenue = weeklyRevenueDeferred.await()
        )
    }

    private fun normalizeWeeklyRevenue(
        rawRevenue: List<PartnerDailyAmount>,
        startOfWeek: LocalDate,
        today: LocalDate
    ): List<PartnerDailyRevenue> {
        val revenueByDate = rawRevenue.associateBy { it.date }
        val daysToShow = ChronoUnit.DAYS.between(startOfWeek, today)
            .coerceAtLeast(0)
            .coerceAtMost((DAYS_IN_WEEK - 1).toLong())
            .toInt()
        return (0..daysToShow).map { offset ->
            val date = startOfWeek.plusDays(offset.toLong())
            PartnerDailyRevenue(
                date = date,
                dayOfWeek = date.dayOfWeek,
                totalAmount = revenueByDate[date]?.totalAmount ?: 0L
            )
        }
    }

    private fun currentWeekRange(zoneId: ZoneId): WeekRange {
        val today = LocalDate.now(zoneId)
        val startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return WeekRange(
            start = startOfWeek,
            endExclusive = startOfWeek.plusDays(DAYS_IN_WEEK.toLong()),
            today = today
        )
    }

    private data class WeekRange(
        val start: LocalDate,
        val endExclusive: LocalDate,
        val today: LocalDate
    )

    companion object {
        private const val DAYS_IN_WEEK = 7
    }
}

data class PartnerMetrics(
    val totalTransactions: Long,
    val totalMembershipPoints: Long,
    val totalStores: Long,
    val totalRedeemedGifts: Long,
    val weeklyRevenue: List<PartnerDailyRevenue>
)

data class PartnerDailyRevenue(
    val date: LocalDate,
    val dayOfWeek: DayOfWeek,
    val totalAmount: Long
)
