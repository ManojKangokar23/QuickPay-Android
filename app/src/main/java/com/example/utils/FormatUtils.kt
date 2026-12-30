package com.example.utils

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

object FormatUtils {

    private val inLocale = Locale.forLanguageTag("en-IN")

    private val integerInrFormat = object : ThreadLocal<DecimalFormat>() {
        override fun initialValue(): DecimalFormat =
            DecimalFormat("₹#,##,##0", DecimalFormatSymbols(inLocale))
    }

    private val decimalInrFormat = object : ThreadLocal<DecimalFormat>() {
        override fun initialValue(): DecimalFormat =
            DecimalFormat("₹#,##,##0.00", DecimalFormatSymbols(inLocale))
    }

    private val dateTimeFormat = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat =
            SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    }

    private val shortTimeFormat = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat =
            SimpleDateFormat("hh:mm a", Locale.getDefault())
    }

    fun formatInr(amount: Double): String {
        val roundedTwoDecimals = (amount * 100.0).roundToInt() / 100.0
        return if (roundedTwoDecimals % 1.0 == 0.0) {
            integerInrFormat.get()?.format(roundedTwoDecimals) ?: "₹${roundedTwoDecimals.toInt()}"
        } else {
            decimalInrFormat.get()?.format(roundedTwoDecimals) ?: "₹$roundedTwoDecimals"
        }
    }

    fun formatWeightDisplay(kg: Double): String {
        val grams = (kg * 1000.0).roundToInt()
        val whole = grams / 1000
        val frac = (grams % 1000) / 10
        val fracStr = if (frac < 10) "0$frac" else "$frac"
        return "$whole.$fracStr kg ($grams g)"
    }

    fun formatDateTime(millis: Long): String {
        return dateTimeFormat.get()?.format(Date(millis)).orEmpty()
    }

    fun formatShortTime(millis: Long): String {
        return shortTimeFormat.get()?.format(Date(millis)).orEmpty()
    }

    fun timeOfDayGreeting(isKannada: Boolean): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return if (isKannada) {
            when {
                hour < 12 -> "ಶುಭೋದಯ"
                hour < 17 -> "ಶುಭ ಮಧ್ಯಾಹ್ನ"
                else -> "ಶುಭ ಸಂಜೆ"
            }
        } else {
            when {
                hour < 12 -> "Good Morning"
                hour < 17 -> "Good Afternoon"
                else -> "Good Evening"
            }
        }
    }
}
