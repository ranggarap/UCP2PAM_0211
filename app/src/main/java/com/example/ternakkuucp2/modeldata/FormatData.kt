package com.example.ternakkuucp2.modeldata

import com.example.ternakkuucp2.R
import com.example.ternakkuucp2.repository.ContainerApp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object FormatData {

    private val localeId = Locale.forLanguageTag("id-ID")

    fun rupiah(value: Long): String =
        NumberFormat.getCurrencyInstance(localeId)
            .format(value)
            .replace(",00", "")

    /** Mengubah "2024-03-12" menjadi "12 Mar 2024". */
    fun tanggalPanjang(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "-"
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = parser.parse(isoDate) ?: return isoDate
            SimpleDateFormat("dd MMM yyyy", localeId).format(date)
        } catch (_: Exception) {
            isoDate
        }
    }

    /** Mengubah "2024-03-12T03:31:16.000Z" menjadi "12 Mar 2024, 10:31". */
    fun waktuLengkap(isoDateTime: String?): String {
        if (isoDateTime.isNullOrBlank()) return "-"
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val date = parser.parse(isoDateTime) ?: return isoDateTime
            SimpleDateFormat("dd MMM yyyy, HH:mm", localeId).format(date)
        } catch (_: Exception) {
            isoDateTime
        }
    }

    /** Menghitung umur ternak dalam format "1 th 8 bl" / "7 bl". */
    fun umur(tanggalLahir: String?): String {
        if (tanggalLahir.isNullOrBlank()) return ContainerApp.string(R.string.age_unknown)
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val lahir = parser.parse(tanggalLahir)
                ?: return ContainerApp.string(R.string.age_unknown)
            val now = Calendar.getInstance()
            val birth = Calendar.getInstance().apply { time = lahir }
            if (birth.after(now)) return ContainerApp.string(R.string.age_not_born)

            var months = (now.get(Calendar.YEAR) - birth.get(Calendar.YEAR)) * 12 +
                (now.get(Calendar.MONTH) - birth.get(Calendar.MONTH))
            if (now.get(Calendar.DAY_OF_MONTH) < birth.get(Calendar.DAY_OF_MONTH)) months--

            val years = months / 12
            val remainingMonths = months % 12
            when {
                months <= 0 -> ContainerApp.string(R.string.age_less_than_month)
                years <= 0 -> ContainerApp.string(R.string.age_months, remainingMonths)
                remainingMonths == 0 -> ContainerApp.string(R.string.age_years, years)
                else -> ContainerApp.string(R.string.age_years_months, years, remainingMonths)
            }
        } catch (_: Exception) {
            ContainerApp.string(R.string.age_unknown)
        }
    }

    fun isValidIsoDate(value: String): Boolean {
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(value)) return false
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            parser.parse(value) != null
        } catch (_: Exception) {
            false
        }
    }

    /** true jika tanggal ISO berada setelah hari ini (tanggal lokal). */
    fun isDateAfterToday(isoDate: String): Boolean {
        if (!isValidIsoDate(isoDate)) return false
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        return isoDate > today
    }

    /** Dipakai DatePicker: "2024-03-12" -> epoch millis (UTC). */
    fun dateToMillis(isoDate: String?): Long? {
        if (isoDate.isNullOrBlank()) return null
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            parser.parse(isoDate)?.time
        } catch (_: Exception) {
            null
        }
    }

    fun millisToDate(millis: Long): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return formatter.format(Date(millis))
    }
}
