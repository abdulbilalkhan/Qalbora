package com.meriibadat.network

import io.ktor.client.HttpClient

/** Platform-specific engines keep the shared repository portable across KMP targets. */
expect fun createPlatformHttpClient(): HttpClient
