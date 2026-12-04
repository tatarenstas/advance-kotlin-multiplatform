package ua.edu.chnu.kkn.advancedkotlinmultiplatform.di

import eu.anifantakis.lib.ksafe.KSafe
import org.koin.dsl.module
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.getDatabaseBuilder

actual val platformModule = module {
    single { getDatabaseBuilder() }
    single { KSafe() }
}
