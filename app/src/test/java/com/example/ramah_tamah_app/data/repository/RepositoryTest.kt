package com.example.ramah_tamah_app.data.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RepositoryTest {

    @Test
    fun testRepoResult_success() {
        val result = repoSuccess("test value")
        assertTrue(result.isSuccess)
        assertEquals("test value", result.value)
        assertNull(result.exception)
    }

    @Test
    fun testRepoResult_failure() {
        val exception = Exception("test error")
        val result = repoFailure<String>(exception)
        assertFalse(result.isSuccess)
        assertNull(result.value)
        assertEquals(exception, result.exception)
    }
}