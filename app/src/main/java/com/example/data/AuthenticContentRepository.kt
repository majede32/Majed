package com.example.data

import com.example.data.content.AdhkarContent
import com.example.data.content.PausesContent
import com.example.data.content.ProgramContent
import com.example.data.content.ScholarsContent
import com.example.domain.AuthenticPause
import com.example.domain.DhikrItem
import com.example.domain.ProgramItem
import com.example.domain.ScholarGuide

object AuthenticContentRepository {
    val programItems: List<ProgramItem> get() = ProgramContent.items
    val scholars: List<ScholarGuide> get() = ScholarsContent.scholars
    val adhkarList: List<DhikrItem> get() = AdhkarContent.list
    val authenticPauses: List<AuthenticPause> get() = PausesContent.pauses
}
