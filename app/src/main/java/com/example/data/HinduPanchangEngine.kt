package com.example.data

import com.example.model.AppDate
import com.example.model.AppLanguage
import com.example.model.PanchangInfo
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

object HinduPanchangEngine {

  private val TITHI_NAMES = arrayOf(
    "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
    "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
    "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi", "Purnima",
    "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
    "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
    "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi", "Amavasya",
  )

  private val HINDI_MAAS_BY_SOLAR_SIGN = arrayOf(
    "Chaitra", "Vaishakha", "Jyeshtha", "Ashadha",
    "Shravana", "Bhadrapada", "Ashwin", "Kartik",
    "Margashirsha", "Pausha", "Magha", "Phalguna",
  )

  fun getPanchangForDate(
    date: AppDate,
    language: AppLanguage = AppLanguage.ENGLISH,
  ): PanchangInfo {
    val jd = toJulianDay(date.year, date.month, date.day, 0.5 / 24.0)
    val t = (jd - 2451545.0) / 36525.0

    val sunMeanAnomaly = normDeg(357.5291092 + 35999.0502909 * t)
    val sunMeanLong = normDeg(280.4664567 + 36000.76982779 * t)
    val sunEqCenter =
      (1.914602 - 0.004817 * t) * sin(degToRad(sunMeanAnomaly)) +
        0.019993 * sin(degToRad(2.0 * sunMeanAnomaly))
    val sunTrueLong = normDeg(sunMeanLong + sunEqCenter)

    val moonMeanLong = normDeg(218.3164477 + 481267.88123421 * t)
    val moonMeanElong = normDeg(297.8501921 + 445267.1114034 * t)
    val moonMeanAnomaly = normDeg(134.9633964 + 477198.8675055 * t)
    val moonArgLat = normDeg(93.2720950 + 483202.0175233 * t)

    val moonCorrection =
      6.288774 * sin(degToRad(moonMeanAnomaly)) +
        1.274027 * sin(degToRad(2.0 * moonMeanElong - moonMeanAnomaly)) +
        0.658314 * sin(degToRad(2.0 * moonMeanElong)) +
        0.213618 * sin(degToRad(2.0 * moonMeanAnomaly)) -
        0.185116 * sin(degToRad(sunMeanAnomaly)) -
        0.114332 * sin(degToRad(2.0 * moonArgLat))

    val moonTrueLong = normDeg(moonMeanLong + moonCorrection)
    val elongation = normDeg(moonTrueLong - sunTrueLong)

    val tithiIndex0 = floor(elongation / 12.0).toInt().coerceIn(0, 29)
    val tithiNum = tithiIndex0 + 1
    val pakshaEn = if (tithiNum <= 15) "Shukla" else "Krishna"
    val tithiEn = TITHI_NAMES[tithiIndex0]

    val maasIdx = ((floor(sunTrueLong / 30.0).toInt() + if (tithiNum > 15) 1 else 0) % 12)
    val maasEn = HINDI_MAAS_BY_SOLAR_SIGN[maasIdx]

    val pakshaLoc = if (language == AppLanguage.HINDI) AppLocalization.HINDI_PAKSHA_MAP[pakshaEn] ?: pakshaEn else pakshaEn
    val tithiLoc = if (language == AppLanguage.HINDI) AppLocalization.HINDI_TITHI_MAP[tithiEn] ?: tithiEn else tithiEn
    val maasLoc = if (language == AppLanguage.HINDI) AppLocalization.HINDI_MAAS_MAP[maasEn] ?: maasEn else maasEn

    val fullLabel = if (tithiNum == 15 || tithiNum == 30) {
      "$maasLoc $tithiLoc"
    } else {
      "$maasLoc $pakshaLoc $tithiLoc"
    }

    val isMajor = tithiEn == "Ekadashi" ||
      tithiEn == "Purnima" ||
      tithiEn == "Amavasya" ||
      tithiEn == "Chaturthi" ||
      tithiEn == "Ashtami" ||
      tithiEn == "Trayodashi"

    val lunarFraction = (elongation / 360.0).toFloat()

    return PanchangInfo(
      date = date,
      tithiNumber = tithiNum,
      paksha = pakshaLoc,
      tithiName = tithiLoc,
      hindiMaas = maasLoc,
      fullTithiLabel = fullLabel,
      isMajorTithi = isMajor,
      lunarPhaseFraction = lunarFraction,
    )
  }

  fun getUpcomingMajorTithis(
    fromDate: AppDate,
    daysAhead: Int = 45,
    language: AppLanguage = AppLanguage.ENGLISH,
  ): List<PanchangInfo> {
    val result = mutableListOf<PanchangInfo>()
    var lastAddedTithi = ""
    for (offset in 0..daysAhead) {
      val date = fromDate.plusDays(offset)
      val info = getPanchangForDate(date, language)
      val key = "${info.hindiMaas}_${info.paksha}_${info.tithiName}"
      if ((offset == 0 || info.isMajorTithi) && key != lastAddedTithi) {
        result.add(info)
        lastAddedTithi = key
      }
    }
    return result
  }

  private fun toJulianDay(year: Int, month: Int, day: Int, dayFraction: Double): Double {
    var y = year
    var m = month
    if (m <= 2) {
      y -= 1
      m += 12
    }
    val a = floor(y / 100.0)
    val b = 2 - a + floor(a / 4.0)
    return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + dayFraction + b - 1524.5
  }

  private fun normDeg(deg: Double): Double {
    var d = deg % 360.0
    if (d < 0) d += 360.0
    return d
  }

  private fun degToRad(deg: Double): Double = deg * PI / 180.0
}
