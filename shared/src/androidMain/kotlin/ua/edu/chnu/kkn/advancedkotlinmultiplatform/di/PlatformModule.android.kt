package ua.edu.chnu.kkn.advancedkotlinmultiplatform.di

import org.koin.android.ext.koin.androidApplication
import org.koin.dsl.module
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.getDatabaseBuilder
import eu.anifantakis.lib.ksafe.KSafe

actual val platformModule = module {
    single { getDatabaseBuilder(androidApplication()) }
    single { KSafe(androidApplication()) }
}
