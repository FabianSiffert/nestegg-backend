package io.siffert.nestegg.backend.common

import java.math.BigDecimal

fun BigDecimal.toApiString(): String = stripTrailingZeros().toPlainString()
