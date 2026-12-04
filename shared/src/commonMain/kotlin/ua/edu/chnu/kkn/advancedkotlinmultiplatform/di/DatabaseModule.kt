package ua.edu.chnu.kkn.advancedkotlinmultiplatform.di

import org.koin.core.module.Module

/** Binds `SavedPostRepository`: Room on Android/JVM/iOS, an in-memory store on the web. */
internal expect val databaseModule: Module
