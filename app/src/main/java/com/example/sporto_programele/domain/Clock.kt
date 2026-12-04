package com.example.sporto_programele.domain

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.flow

/**
 * Current time, re-emitted when the day changes (checked once a minute), so "this week"
 * rolls over at Monday midnight even if the app stays open.
 */
fun minuteClock(): Flow<Long> = flow {
    while (true) {
        emit(System.currentTimeMillis())
        delay(60_000)
    }
}.distinctUntilChangedBy { Weeks.startOfDay(it) }
