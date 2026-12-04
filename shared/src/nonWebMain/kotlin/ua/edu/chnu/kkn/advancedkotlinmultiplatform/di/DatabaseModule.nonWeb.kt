package ua.edu.chnu.kkn.advancedkotlinmultiplatform.di

import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.DaymarkDatabase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.getRoomDatabase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.saved.RoomSavedPostRepository
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.SavedPostRepository

/**
 * The platform module supplies `RoomDatabase.Builder<DaymarkDatabase>`; a Koin `single`
 * guarantees one database instance for the whole application.
 */
internal actual val databaseModule = module {
    single<DaymarkDatabase> { getRoomDatabase(get()) }
    single { get<DaymarkDatabase>().savedPostDao() }
    single { get<DaymarkDatabase>().postReactionsDao() }
    single { get<DaymarkDatabase>().postTagDao() }
    singleOf(::RoomSavedPostRepository) { bind<SavedPostRepository>() }
}
