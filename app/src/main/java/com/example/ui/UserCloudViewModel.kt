package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CloudAppConfig
import com.example.data.model.CloudBannerAd
import com.example.data.model.CloudHadith
import com.example.data.model.CloudLiveNotification
import com.example.data.model.CloudMainNotice
import com.example.data.model.CloudNotification
import com.example.data.model.CloudSplashAd
import com.example.data.model.CloudSponsor
import com.example.data.model.CloudStatus
import com.example.data.model.CloudStory
import com.example.data.model.CloudStoryPart
import com.example.data.model.CloudUpdateConfig
import com.example.data.model.UserAccountStatus
import com.example.data.remote.CloudContentRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

@OptIn(ExperimentalCoroutinesApi::class)
class UserCloudViewModel(
    private val repository: CloudContentRepository
) : ViewModel() {

    private val currentUserUid = MutableStateFlow<String?>(null)

    val activeCloudHadiths: StateFlow<CloudUiState<List<CloudHadith>>> =
        repository.observeActiveCloudHadiths()
            .asUiState("observeActiveCloudHadiths")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = CloudUiState.Loading
            )

    val activeCloudStatuses: StateFlow<CloudUiState<List<CloudStatus>>> =
        repository.observeActiveCloudStatuses()
            .asUiState("observeActiveCloudStatuses")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = CloudUiState.Loading
            )

    val activeCloudSponsors: StateFlow<CloudUiState<List<CloudSponsor>>> =
        repository.observeActiveCloudSponsors()
            .asUiState("observeActiveCloudSponsors")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = CloudUiState.Loading
            )

    val activeCloudNotifications: StateFlow<CloudUiState<List<CloudNotification>>> =
        repository.observeActiveCloudNotifications()
            .asUiState("observeActiveCloudNotifications")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = CloudUiState.Loading
            )

    val activeCloudStories: StateFlow<CloudUiState<List<CloudStory>>> =
        currentUserUid
            .flatMapLatest { uid ->
                if (uid.isNullOrBlank()) {
                    flowOf(CloudUiState.Success(emptyList()))
                } else {
                    repository.observeActiveCloudStories()
                        .asUiState("observeActiveCloudStories")
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = CloudUiState.Loading
            )

    fun observeStoryParts(storyId: String): Flow<List<CloudStoryPart>> =
        currentUserUid.flatMapLatest { uid ->
            if (uid.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                repository.observeActiveStoryParts(storyId)
                    .catch { error ->
                        val firestoreError = unwrapFirestoreException(error)
                        if (firestoreError == null && error is CancellationException) throw error
                        Log.w(TAG, "Error observing story parts for $storyId", firestoreError ?: error)
                        emit(emptyList())
                    }
            }
        }

    val appConfig: StateFlow<CloudAppConfig?> =
        repository.observeAppConfig()
            .catchNullable("observeAppConfig")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = null
            )

    val userStatus: StateFlow<UserAccountStatus> =
        currentUserUid
            .flatMapLatest { uid ->
                if (uid.isNullOrBlank()) {
                    flowOf(UserAccountStatus())
                } else {
                    repository.observeUserStatus(uid)
                        .catch { error ->
                            val firestoreError = unwrapFirestoreException(error)
                            if (firestoreError == null && error is CancellationException) throw error
                            Log.w(TAG, "Error observing userStatus", firestoreError ?: error)
                            emit(UserAccountStatus())
                        }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UserAccountStatus()
            )

    val mainNotice: StateFlow<CloudMainNotice?> =
        repository.observeMainNotice()
            .catchNullable("observeMainNotice")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = null
            )

    val splashAd: StateFlow<CloudSplashAd?> =
        repository.observeSplashAd()
            .catchNullable("observeSplashAd")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = null
            )

    val bannerAd: StateFlow<CloudBannerAd?> =
        repository.observeBannerAd()
            .catchNullable("observeBannerAd")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = null
            )

    val liveNotification: StateFlow<CloudLiveNotification?> =
        currentUserUid
            .flatMapLatest { uid ->
                if (uid.isNullOrBlank()) {
                    flowOf(null)
                } else {
                    repository.observeLiveNotification()
                        .catchNullable("observeLiveNotification")
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = null
            )

    val updateConfig: StateFlow<CloudUpdateConfig?> =
        repository.observeUpdateConfig()
            .catchNullable("observeUpdateConfig")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = null
            )

    fun onAuthUserChanged(uid: String?, appLanguageCode: String) {
        currentUserUid.value = uid
        if (!uid.isNullOrBlank()) {
            syncUserProfile(appLanguageCode)
        }
    }

    fun syncUserProfile(appLanguageCode: String) {
        if (currentUserUid.value.isNullOrBlank()) return
        viewModelScope.launch {
            repository.upsertCurrentUserProfile(appLanguageCode)
        }
    }

    fun setOnlineStatus(online: Boolean) {
        viewModelScope.launch {
            repository.setOnlineStatus(online)
        }
    }

    suspend fun markOfflineBeforeSignOut() {
        repository.setOnlineStatus(false)
    }

    private fun <T> Flow<T?>.catchNullable(label: String): Flow<T?> =
        this.catch { error ->
            val firestoreError = unwrapFirestoreException(error)
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error in $label", firestoreError ?: error)
            emit(null)
        }

    private fun <T> Flow<T>.asUiState(label: String): Flow<CloudUiState<T>> =
        this.map<T, CloudUiState<T>> { CloudUiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreException(error)
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error in $label", rootError)
                emit(CloudUiState.Error(rootError.localizedMessage ?: "Cloud sync error"))
            }

    private fun unwrapFirestoreException(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private companion object {
        const val TAG = "UserCloudVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
