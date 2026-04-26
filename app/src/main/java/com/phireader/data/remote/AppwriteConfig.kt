package com.phireader.data.remote

import android.content.Context
import io.appwrite.Client

object AppwriteConfig {
    const val ENDPOINT = "https://fra.cloud.appwrite.io/v1"
    const val PROJECT_ID = "69ee6c8600017310ca62"
    const val DATABASE_ID = "69ee715c0038680fdf93"
    const val COLLECTION_ID = "69ee7194000bbe016ef6"

    fun createClient(context: Context): Client {
        return Client(context)
            .setEndpoint(ENDPOINT)
            .setProject(PROJECT_ID)
            .setSelfSigned(true)
    }
}
