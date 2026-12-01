package org.example.project

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SharedCommonTest {

    @Test
    fun platformGreetingMentionsPlatform() {
        val platform = namaPlatform()
        assertEquals("Halo dari $platform!", getGreetingMessage())
        assertEquals("LaporKampus berjalan di $platform", sapaan())
        val greeting = Greeting().greet()
        assertTrue(greeting.contains("Marcel Kevin Togap Siagian"))
        assertTrue(greeting.contains("123140054"))
        assertTrue(greeting.contains(platform))
    }
}