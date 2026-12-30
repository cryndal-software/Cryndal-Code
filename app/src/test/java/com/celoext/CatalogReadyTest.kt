package com.celoext

import com.celoext.api.ModelInfo
import com.celoext.api.ProviderInfo
import com.celoext.data.catalogReady
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogReadyTest {
    @Test fun emptySnapshotIsNotReady() {
        assertFalse(catalogReady(emptyList()))
    }

    @Test fun providerWithoutModelsIsNotReady() {
        assertFalse(catalogReady(listOf(ProviderInfo(id = "opencode", name = "OpenCode"))))
    }

    @Test fun providerWithFreeModelsIsReady() {
        val model = ModelInfo(id = "big-pickle", name = "Big Pickle", providerID = "opencode")
        val provider = ProviderInfo(id = "opencode", name = "OpenCode", models = mapOf(model.id to model))
        assertTrue(catalogReady(listOf(provider)))
    }
}
