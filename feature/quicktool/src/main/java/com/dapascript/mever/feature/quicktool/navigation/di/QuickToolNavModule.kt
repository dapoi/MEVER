package com.dapascript.mever.feature.quicktool.navigation.di

import com.dapascript.mever.core.navigation.base.BaseNavGraph
import com.dapascript.mever.feature.quicktool.navigation.QuickToolNavGraphImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(ActivityRetainedComponent::class)
internal abstract class QuickToolNavModule {

    @Binds
    @IntoSet
    abstract fun provideQuickToolNavGraph(
        quickToolNavGraphImpl: QuickToolNavGraphImpl
    ): BaseNavGraph
}
