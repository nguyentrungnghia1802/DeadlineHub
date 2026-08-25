package com.deadlinehub.app.data.source

import com.deadlinehub.app.core.model.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SourceRegistryTest {
    @Test
    fun `known package names map to correct SourceType`() {
        assertEquals(SourceType.ZALO, SourceRegistry.getSourceTypeForPackage("com.zing.zalo"))
        assertEquals(
            SourceType.MESSENGER,
            SourceRegistry.getSourceTypeForPackage("com.facebook.orca")
        )
        assertEquals(
            SourceType.MESSENGER,
            SourceRegistry.getSourceTypeForPackage("com.facebook.mlite")
        )
        assertEquals(
            SourceType.LINE,
            SourceRegistry.getSourceTypeForPackage("jp.naver.line.android")
        )
        assertEquals(SourceType.SLACK, SourceRegistry.getSourceTypeForPackage("com.Slack"))
        assertEquals(SourceType.SLACK, SourceRegistry.getSourceTypeForPackage("com.slack"))
        assertEquals(
            SourceType.WEBEX,
            SourceRegistry.getSourceTypeForPackage("com.cisco.wx2.android")
        )
        assertEquals(SourceType.ASANA, SourceRegistry.getSourceTypeForPackage("com.asana.app"))
        assertEquals(
            SourceType.GMAIL,
            SourceRegistry.getSourceTypeForPackage("com.google.android.gm")
        )
    }

    @Test
    fun `unknown or null packages safely return UNKNOWN`() {
        assertEquals(SourceType.UNKNOWN, SourceRegistry.getSourceTypeForPackage(null))
        assertEquals(
            SourceType.UNKNOWN,
            SourceRegistry.getSourceTypeForPackage("com.random.unsupported")
        )
        assertFalse(SourceRegistry.isSupportedPackage("com.random.unsupported"))
        assertFalse(SourceRegistry.isSupportedPackage(null))
    }

    @Test
    fun `isSupportedPackage correctly identifies supported apps`() {
        assertTrue(SourceRegistry.isSupportedPackage("com.zing.zalo"))
        assertTrue(SourceRegistry.isSupportedPackage("com.facebook.orca"))
        assertTrue(SourceRegistry.isSupportedPackage("jp.naver.line.android"))
    }

    @Test
    fun `metadata provides separate display and integration info`() {
        val zaloMeta = SourceRegistry.getMetadata(SourceType.ZALO)
        assertEquals("Zalo", zaloMeta.displayName)
        assertTrue(zaloMeta.isNotificationBacked)
        assertFalse(zaloMeta.isApiBacked)

        val gmailMeta = SourceRegistry.getMetadata(SourceType.GMAIL)
        assertEquals("Gmail", gmailMeta.displayName)
        assertFalse(gmailMeta.isNotificationBacked)
        assertTrue(gmailMeta.isApiBacked)
    }
}
