package ai.complead.examples.bank

import ai.complead.signals.Region
import org.junit.Assert.assertNotNull
import org.junit.Test

class SignalsRegionTest {
    @Test
    fun theConfiguredRegionIsAnSdkRegion() {
        assertNotNull(Region.valueOf(BuildConfig.SIGNALS_REGION))
    }
}
