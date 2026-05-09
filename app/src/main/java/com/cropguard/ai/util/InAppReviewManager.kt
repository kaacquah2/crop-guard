package com.cropguard.ai.util

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.play.core.review.ReviewManagerFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InAppReviewManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val reviewManager = ReviewManagerFactory.create(context)
    private val tag = "InAppReview"

    /**
     * Launches the in-app review flow if conditions are met.
     * Note: Play Store logic decides if the prompt is actually shown to the user.
     */
    fun launchReviewFlow(activity: Activity) {
        val request = reviewManager.requestReviewFlow()
        request.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val reviewInfo = task.result
                val flow = reviewManager.launchReviewFlow(activity, reviewInfo)
                flow.addOnCompleteListener { _ ->
                    // The flow has finished. The API does not indicate whether the user
                    // reviewed or not, or even whether the review dialog was shown.
                    Log.i(tag, "Review flow completed.")
                }
            } else {
                Log.w(tag, "Review flow request failed: ${task.exception?.message}")
            }
        }
    }
}
