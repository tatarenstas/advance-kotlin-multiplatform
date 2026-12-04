package ua.edu.chnu.kkn.advancedkotlinmultiplatform.di

import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.saved.InMemorySavedPostRepository
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.SavedPostRepository

internal actual val databaseModule = module {
    singleOf(::InMemorySavedPostRepository) { bind<SavedPostRepository>() }
}
