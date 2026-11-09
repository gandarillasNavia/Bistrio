package com.bistrio.app

import kotlin.test.Test
import kotlin.test.assertEquals

// Prueba de humo: confirma que commonTest se ejecuta. Las pruebas reales del dominio llegan con cada HU.
class SharedCommonTest {
    @Test
    fun commonTestSeEjecuta() {
        assertEquals(3, 1 + 2)
    }
}
