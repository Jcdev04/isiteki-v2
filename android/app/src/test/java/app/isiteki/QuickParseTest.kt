package app.isiteki

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class QuickParseTest {
    private val today = LocalDate.of(2026, 12, 27)   // a Sunday
    private val areas = listOf("w" to "Trabajo", "p" to "Personal", "c" to "Casa", "cn" to "Casa nueva", "f" to "Educación")
    private fun q(text: String, vararg off: String) = parseQuick(text, today, areas, off.toSet())
    private fun day(text: String) = q(text).day?.toString()
    private fun time(text: String) = q(text).time?.let { "%d:%02d".format(it / 60, it % 60) }

    @Test fun `everything in one line`() {
        val r = q("Comprar regalo mañana 3pm 30min p1 #personal")
        assertEquals("Comprar regalo", r.title)
        assertEquals("2026-12-28", r.day.toString())
        assertEquals(15 * 60, r.time)
        assertEquals(30, r.duration)
        assertEquals(1, r.priority)
        assertEquals("p", r.areaId)
        assertEquals(5, r.found.size)
    }

    @Test fun `plain text stays as it is`() {
        for (t in listOf("Comprar pan", "Llamar a Marta", "Leer 3 capítulos", "Ver Apollo 13", "Pagar p5", "Revisar app", "Plan B", "Hoyo del jardín"))
            assertEquals(Quick(t), q(t))
    }

    @Test fun `days by name`() {
        assertEquals("2026-12-27", day("Barrer hoy"))
        assertEquals("2026-12-28", day("Barrer MAÑANA"))
        assertEquals("2026-12-28", day("Barrer manana"))
        assertEquals("2026-12-29", day("Barrer pasado mañana"))
        assertEquals("2027-01-01", day("Barrer el viernes"))
        assertEquals("2026-12-30", day("Barrer miércoles"))
        assertEquals("2027-01-03", day("Barrer domingo"))   // today is Sunday: the next one
        assertEquals("Barrer", q("Barrer para el viernes").title)
        assertEquals("Barrer", q("Barrer pasado mañana").title)
    }

    @Test fun `a weekday with its number`() {
        assertEquals("2027-01-08", day("Cita viernes 8"))
        assertEquals("Cita", q("Cita viernes 8").title)
        assertEquals("2027-01-01", day("Cita viernes 3pm"))
        assertEquals("15:00", time("Cita viernes 3pm"))
        assertNull(day("Cita viernes 9"))   // no Friday 9 near: not guessed
    }

    @Test fun `dates with numbers`() {
        assertEquals("2027-01-15", day("Pagar 15/1"))
        assertEquals("2026-12-31", day("Pagar 31/12"))
        assertEquals("2027-01-15", day("Pagar el 15 de enero"))
        assertEquals("2027-01-15", day("Pagar viernes 15 de enero"))
        assertEquals("Pagar", q("Pagar viernes 15 de enero").title)
        assertEquals("2027-03-02", day("Pagar 2 mar"))
        assertEquals("2028-02-29", day("Pagar 29 de febrero de 2028"))
        assertEquals("2027-09-05", day("Pagar 5 de setiembre"))
        assertNull(day("Pagar 31/2"))
        assertNull(day("Comprar 1/2 kilo de queso"))
        assertEquals("2027-02-01", day("Pagar el 1/2"))
        assertNull(day("Pagar 1/12/2020"))
    }

    @Test fun `what sounds like a day and is not`() {
        assertNull(day("Correr por la mañana"))
        assertNull(day("Clase todos los viernes"))
        assertNull(day("Yoga cada lunes"))
        assertNull(day("Revisar lo del viernes pasado"))
        assertEquals("2026-12-28", day("Correr mañana por la mañana"))
    }

    @Test fun `hours`() {
        assertEquals("15:00", time("Cita 3pm"))
        assertEquals("15:30", time("Cita a las 3:30 pm"))
        assertEquals("9:00", time("Cita 9 a.m."))
        assertEquals("0:00", time("Cita 12am"))
        assertEquals("12:00", time("Cita 12 pm"))
        assertEquals("15:00", time("Cita a las 15:00"))
        assertEquals("9:30", time("Cita 09:30"))
        assertEquals("15:00", time("Cita a las 3 de la tarde"))
        assertEquals("9:00", time("Cita 9 de la mañana"))
        assertEquals("20:00", time("Cena 8 de la noche"))
        assertEquals("12:00", time("Almuerzo al mediodía"))
        assertEquals("Cita", q("Cita a las 9 a.m.").title)
        assertNull(day("Cita 9 de la mañana"))
    }

    @Test fun `an hour in doubt stays as text`() {
        assertNull(time("Cita a las 3"))
        assertNull(time("Cita 10:30"))
        assertNull(time("Cita 25:00"))
        assertNull(time("Cita 13pm"))
        assertEquals("Cita a las 3", q("Cita a las 3").title)
    }

    @Test fun `how long`() {
        assertEquals(30, q("Leer 30min").duration)
        assertEquals(60, q("Leer 1h").duration)
        assertEquals(90, q("Leer 1h30").duration)
        assertEquals(90, q("Leer 1 hora y media").duration)
        assertEquals(120, q("Leer por 2 horas").duration)
        assertEquals(30, q("Leer media hora").duration)
        assertEquals(15, q("Leer 10 minutos").duration)   // in quarters of an hour, up
        assertNull(q("Llamar en 2 horas").duration)
        assertNull(q("Pastilla cada 8 horas").duration)
        assertEquals("Leer", q("Leer por 2 horas").title)
    }

    @Test fun `the area must exist`() {
        assertEquals("w", q("Informe #trabajo").areaId)
        assertEquals("f", q("Curso #educacion").areaId)
        assertEquals("cn", q("Pintar #casa nueva").areaId)
        assertEquals("c", q("Pintar #casa hoy").areaId)
        assertNull(q("Informe #trabajos").areaId)
        assertEquals("Informe #otra", q("Informe #otra").title)
    }

    @Test fun `turned back into text`() {
        val key = q("Ver Mañana Azul").found.single().key
        val r = q("Ver Mañana Azul", key)
        assertEquals("Ver Mañana Azul", r.title)
        assertNull(r.day)
    }

    @Test fun `only marks is a title, never an empty task`() {
        assertEquals(Quick("mañana"), q("mañana"))
        assertEquals(Quick("p1 3pm"), q(" p1 3pm "))
    }

    @Test fun `what is left reads well`() {
        assertEquals("Llamar a Ana, traer pan", q("Llamar a Ana mañana, traer pan").title)
        assertEquals("Reunión", q("Mañana 3pm - Reunión").title)
    }

    @Test fun `one task per line`() {
        assertEquals(listOf("Pan", "Leche", "Huevos", "Sal"), quickLines("- Pan\n\n* Leche\n3. Huevos\n[ ] Sal\n"))
        assertEquals(listOf("- Pan"), quickLines("- Pan"))
        assertEquals(listOf("2 kilos de papa", "Sal"), quickLines("2 kilos de papa\r\nSal"))
        assertEquals(emptyList<String>(), quickLines(" \n "))
    }

    @Test fun `a fraction is not a date`() {
        val today = LocalDate.parse("2026-12-30")
        for (t in listOf("Comprar tornillos 3/8", "Tubo 5/8", "Harina 1/2 kilo")) { assertEquals(t, parseQuick(t, today).title); assertEquals(null, parseQuick(t, today).day) }
        assertEquals(LocalDate.parse("2027-08-03"), parseQuick("Dentista el 3/8", today).day)
        assertEquals(LocalDate.parse("2027-08-04"), parseQuick("Dentista 4/8", today).day)
    }

    @Test fun `taking the hour away leaves no other hour in its place`() {
        val today = LocalDate.parse("2026-12-30")
        val read = parseQuick("Cita 08:30 pm", today)
        assertEquals(20 * 60 + 30, read.time)
        val text = parseQuick("Cita 08:30 pm", today, off = read.found.map { it.key }.toSet())
        assertEquals(null, text.time)
        assertEquals("Cita 08:30 pm", text.title)
    }
}
