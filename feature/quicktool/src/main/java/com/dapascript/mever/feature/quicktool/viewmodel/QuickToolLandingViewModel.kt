package com.dapascript.mever.feature.quicktool.viewmodel

import com.dapascript.mever.core.common.base.BaseViewModel
import com.dapascript.mever.core.data.repository.SubscriptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
internal class QuickToolLandingViewModel @Inject constructor(
    subscriptionRepository: SubscriptionRepository
) : BaseViewModel() {
    val isProActive = subscriptionRepository.isProActive
}
