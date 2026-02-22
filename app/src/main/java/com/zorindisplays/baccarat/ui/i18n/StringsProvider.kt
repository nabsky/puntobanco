package com.zorindisplays.baccarat.ui.i18n

import com.zorindisplays.baccarat.model.Language

fun stringsFor(lang: Language): Strings = when (lang) {
    Language.EN -> StringsEn
    Language.ES -> StringsEs
    Language.PT -> StringsPt
    Language.FR -> StringsFr
    Language.ZH -> StringsZh
}