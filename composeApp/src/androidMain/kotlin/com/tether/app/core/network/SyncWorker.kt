package com.tether.app.core.network

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import com.tether.app.core.domain.repository.FeedRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class SyncWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams), KoinComponent {

    private val feedRepository: FeedRepository by inject()

    override suspend fun doWork(): ListenableWorker.Result {
        return try {
            // Wake up, ping all RSS servers, save to database, extract text for offline, then go back to sleep.
            val result = feedRepository.syncAllFeeds()
            if (result.isSuccess) {
                ListenableWorker.Result.success()
            } else {
                ListenableWorker.Result.retry()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            ListenableWorker.Result.retry()
        }
    }
}
