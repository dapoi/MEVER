package com.dapascript.mever.feature.collection.navigation.di

import com.dapascript.mever.core.navigation.base.BaseNavGraph
import com.dapascript.mever.feature.collection.navigation.CollectionNavGraphImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(ActivityRetainedComponent::class)
internal abstract class CollectionNavModule {

    @Binds
    @IntoSet
    abstract fun provideCollectionNavGraphImpl(collectionNavGraphImpl: CollectionNavGraphImpl): BaseNavGraph
}