package com.example.sporto_programele

import com.example.sporto_programele.puslapiai.skaiciuotiApimti
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun apimtiesSkaiciavimas_teisingas() {

        val rezultatas = skaiciuotiApimti(
            svoris = 80,
            pakartojimai = 10,
            serijos = 3
        )

        assertEquals(2400, rezultatas)
    }
}