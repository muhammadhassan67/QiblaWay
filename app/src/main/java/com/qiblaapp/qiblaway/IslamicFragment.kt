package com.qiblaapp.qiblaway

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.qiblaapp.qiblaway.databinding.FragmentIslamicBinding
import java.util.Calendar

class IslamicFragment : Fragment() {

    private var _binding: FragmentIslamicBinding? = null
    private val binding get() = _binding!!

    private val islamicQuotes = listOf(
        Pair(
            "The best among you are those who have the best manners and character.",
            "Sahih al-Bukhari"
        ),
        Pair(
            "Allah does not burden a soul beyond that it can bear.",
            "Quran 2:286"
        ),
        Pair(
            "Speak good or remain silent.",
            "Sahih al-Bukhari"
        ),
        Pair(
            "The strongest among you is the one who controls his anger.",
            "Sahih al-Bukhari"
        ),
        Pair(
            "Make things easy, do not make them difficult. Give glad tidings and do not drive people away.",
            "Sahih al-Bukhari"
        ),
        Pair(
            "Whoever believes in Allah and the Last Day, let him speak good or remain silent.",
            "Sahih Muslim"
        ),
        Pair(
            "Indeed, with hardship comes ease.",
            "Quran 94:6"
        ),
        Pair(
            "The merciful are shown mercy by the Most Merciful. Show mercy to those on earth, and the One above the heavens will show mercy to you.",
            "Sunan al-Tirmidhi"
        ),
        Pair(
            "Do not waste water even if you are on a flowing river.",
            "Sunan Ibn Majah"
        ),
        Pair(
            "Smiling at your brother is charity.",
            "Sunan al-Tirmidhi"
        ),
        Pair(
            "None of you truly believes until he loves for his brother what he loves for himself.",
            "Sahih al-Bukhari"
        ),
        Pair(
            "The world is a prison for the believer and a paradise for the disbeliever.",
            "Sahih Muslim"
        ),
        Pair(
            "Take advantage of five before five: your youth before old age, your health before illness, your wealth before poverty, your free time before being busy, and your life before death.",
            "Shu'ab al-Iman"
        ),
        Pair(
            "Whoever removes a worldly hardship from a believer, Allah will remove one of the hardships of the Day of Resurrection from him.",
            "Sahih Muslim"
        ),
        Pair(
            "Be in this world as though you were a stranger or a wayfarer.",
            "Sahih al-Bukhari"
        ),
        Pair(
            "Richness is not having many possessions, but richness is being content with oneself.",
            "Sahih al-Bukhari"
        ),
        Pair(
            "The best of deeds are those done regularly, even if they are few.",
            "Sahih al-Bukhari"
        ),
        Pair(
            "Allah is beautiful and loves beauty.",
            "Sahih Muslim"
        ),
        Pair(
            "Verily, Allah does not look at your appearance or wealth, but rather He looks at your hearts and actions.",
            "Sahih Muslim"
        ),
        Pair(
            "And He is with you wherever you are.",
            "Quran 57:4"
        ),
        Pair(
            "So remember Me; I will remember you.",
            "Quran 2:152"
        ),
        Pair(
            "And seek help through patience and prayer.",
            "Quran 2:45"
        ),
        Pair(
            "The pen has been lifted and the pages have dried.",
            "Sunan al-Tirmidhi"
        ),
        Pair(
            "Whoever is not grateful to people is not grateful to Allah.",
            "Sunan Abu Dawud"
        ),
        Pair(
            "Feed the hungry, visit the sick, and free the captive.",
            "Sahih al-Bukhari"
        ),
        Pair(
            "The most beloved of deeds to Allah are the most consistent, even if small.",
            "Sahih Muslim"
        ),
        Pair(
            "Make du'a to Allah and be confident of being answered.",
            "Sunan al-Tirmidhi"
        ),
        Pair(
            "Whoever follows a path to seek knowledge, Allah will make easy for him a path to Paradise.",
            "Sahih Muslim"
        ),
        Pair(
            "The best charity is that given when you are healthy and hopeful.",
            "Sahih al-Bukhari"
        ),
        Pair(
            "Every act of kindness is charity.",
            "Sahih al-Bukhari"
        )
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentIslamicBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        showHijriDate()
        showDailyQuote()
        showIslamicFacts()

        binding.btnNewQuote.setOnClickListener {
            showRandomQuote()
        }
    }

    private fun showHijriDate() {
        val hijri = gregorianToHijri()
        binding.tvHijriDate.text = hijri.first
        binding.tvHijriMonth.text = hijri.second
        binding.tvGregorianDate.text = getGregorianDate()
    }

    private fun gregorianToHijri(): Pair<String, String> {
        val cal = Calendar.getInstance()
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = cal.get(Calendar.MONTH) + 1
        val year = cal.get(Calendar.YEAR)

        // Gregorian to Julian Day Number
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        var jdn = day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045

        // Julian Day to Hijri
        val l = jdn - 1948440 + 10632
        val n = (l - 1) / 10631
        val l2 = l - 10631 * n + 354
        val j = ((10985 - l2) / 5316) * ((50 * l2) / 17719) +
                (l2 / 5670) * ((43 * l2) / 15238)
        val l3 = l2 - ((30 - j) / 15) * ((17719 * j) / 50) -
                (j / 16) * ((15238 * j) / 43) + 29
        val hijriMonth = (24 * l3) / 709
        val hijriDay = l3 - (709 * hijriMonth) / 24
        val hijriYear = 30 * n + j - 30

        val monthNames = listOf(
            "Muharram", "Safar", "Rabi al-Awwal", "Rabi al-Thani",
            "Jumada al-Awwal", "Jumada al-Thani", "Rajab", "Sha'ban",
            "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
        )

        val monthName = if (hijriMonth in 1..12) monthNames[hijriMonth - 1] else "Unknown"
        return Pair("$hijriDay $monthName $hijriYear AH", monthName)
    }

    private fun getGregorianDate(): String {
        val cal = Calendar.getInstance()
        val months = listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = months[cal.get(Calendar.MONTH)]
        val year = cal.get(Calendar.YEAR)
        return "$day $month $year"
    }

    private fun showDailyQuote() {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val index = dayOfYear % islamicQuotes.size
        val quote = islamicQuotes[index]
        binding.tvQuote.text = "\"${quote.first}\""
        binding.tvQuoteSource.text = "— ${quote.second}"
    }

    private fun showRandomQuote() {
        val index = (islamicQuotes.indices).random()
        val quote = islamicQuotes[index]
        binding.tvQuote.text = "\"${quote.first}\""
        binding.tvQuoteSource.text = "— ${quote.second}"
    }

    private fun showIslamicFacts() {
        binding.tvPillars.text = "5 Pillars of Islam"
        binding.tvPillarsDetail.text =
            "Shahada · Salah · Zakat · Sawm · Hajj"
        binding.tvCaliphate.text = "Islamic Calendar"
        binding.tvCaliphateDetail.text =
            "Lunar calendar with 12 months and 354 or 355 days per year"
        binding.tvMosques.text = "Masjid al-Haram"
        binding.tvMosquesDetail.text =
            "The Grand Mosque in Makkah — the largest mosque in the world"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}