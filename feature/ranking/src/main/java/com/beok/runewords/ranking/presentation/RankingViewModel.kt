package com.beok.runewords.ranking.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.beok.runewords.common.ext.resourceIDByName
import com.beok.runewords.common.model.Result
import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.model.asResult
import com.beok.runewords.ranking.domain.RankingRepository
import com.beok.runewords.ranking.domain.model.RuneRanking
import com.beok.runewords.ranking.presentation.model.RankingRuneItem
import com.beok.runewords.ranking.presentation.model.RankingRuneWordItem
import com.beok.runewords.ranking.presentation.model.RankingState
import com.beok.runewords.ranking.presentation.model.rankChange
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
internal class RankingViewModel @Inject constructor(
    rankingRepository: RankingRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val rankingState: StateFlow<RankingState> = rankingRepository.fetchRanking()
        .asResult()
        .map { rankingResult ->
            when (rankingResult) {
                is Result.Error -> RankingState.Failed
                Result.Loading -> RankingState.Loading
                is Result.Success -> rankingResult.data.toState()
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = RankingState.None
        )

    // 연도는 빼고 "12.11"처럼 줄입니다. 형식이 다르면 받은 값을 그대로 씁니다.
    private fun String.toShortDate(): String = runCatching {
        LocalDate.parse(this).let { "${it.monthValue}.${it.dayOfMonth}" }
    }.getOrDefault(this)

    private fun List<String>.toKnownRunes(): List<Rune> = mapNotNull(Rune::findByName).distinct()

    // 앱이 모르는 이름(새 룬워드, 오타 등)은 표시하지 않습니다.
    private fun RuneRanking.toState(): RankingState {
        // 전주 목록도 같은 방법으로 걸러야 화면에 보이는 순위끼리 비교합니다.
        val previousRunes = previousRunes.toKnownRunes()
        val previousRuneWords = previousRuneWords.filter { context.resourceIDByName(it) > 0 }
        val runes = runes.toKnownRunes().mapIndexed { index, rune ->
            RankingRuneItem(rune = rune, change = rankChange(rune, index + 1, previousRunes))
        }
        val runeWords = runeWords
            .map { RankingRuneWordItem(name = it, nameResourceID = context.resourceIDByName(it)) }
            .filter { it.nameResourceID > 0 }
            .mapIndexed { index, runeWord ->
                runeWord.copy(change = rankChange(runeWord.name, index + 1, previousRuneWords))
            }
        if (runes.isEmpty() && runeWords.isEmpty()) return RankingState.Empty
        return RankingState.Content(
            periodDays = periodDays,
            startDate = startDate.toShortDate(),
            endDate = endDate.toShortDate(),
            runes = runes.toImmutableList(),
            runeWords = runeWords.toImmutableList()
        )
    }
}
