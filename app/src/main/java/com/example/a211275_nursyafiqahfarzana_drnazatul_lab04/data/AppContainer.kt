/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.data

import android.content.Context
import com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.data.local.FoodDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * App container for Dependency injection.
 */
interface AppContainer {
    val foodRepository: FoodRepository
}

/**
 * [AppContainer] implementation that provides instance of [OfflineFoodRepository]
 */
class AppDataContainer(private val context: Context) : AppContainer {
    /**
     * Implementation for [FoodRepository]
     */
    override val foodRepository: FoodRepository by lazy {
        OfflineFoodRepository(
            FoodDatabase.getDatabase(
                context,
                CoroutineScope(SupervisorJob() + Dispatchers.IO)
            ).foodDao()
        )
    }
}