package com.meetroll.escritorio.o2viewmodel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.meetroll.escritorio.o0dto.DatosEventoDTO;
import com.meetroll.escritorio.o0dto.EventoDTO;
import com.meetroll.escritorio.o0dto.LugarDTO;
import com.meetroll.escritorio.o0dto.TipoEventoDTO;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de los datos que envía el formulario al crear (CU-05) y al editar (CU-06) un evento.
 */
class FormularioEventoViewModelTest {

    private final FormularioEventoViewModel formulario = new FormularioEventoViewModel(null);
    private final LugarDTO tienda = new LugarDTO("Rol&Dados", "Calle Mayor 1", "Ciudad Real", 38.99, -3.93);

    @Test
    void hacenFaltaLaFechaYLaHora() {
        assertTrue(formulario.faltaLaFecha());

        formulario.fechaProperty().set(LocalDate.of(2027, 3, 6));
        assertTrue(formulario.faltaLaFecha());

        formulario.horaProperty().set(LocalTime.of(17, 0));
        assertFalse(formulario.faltaLaFecha());
    }

    @Test
    void reuneLosDatosDelFormulario() {
        rellenar();
        formulario.descripcionProperty().set("Nivel principiante");
        formulario.imagenUrlProperty().set("https://ejemplo.es/catan.png");
        formulario.aforoProperty().set("16");

        assertEquals(new DatosEventoDTO("Torneo de Catan", "Nivel principiante", "https://ejemplo.es/catan.png",
                LocalDateTime.of(2027, 3, 6, 17, 0), 16, 3, tienda), formulario.crearDatos());
    }

    @Test
    void losDatosOpcionalesVaciosSonNull() {
        rellenar();
        formulario.descripcionProperty().set("   ");

        DatosEventoDTO datos = formulario.crearDatos();
        assertNull(datos.descripcion());
        assertNull(datos.imagenUrl());
        assertNull(datos.aforo());
    }

    @Test
    void alEditarSinCambiarNadaLosDatosSonLosMismos() {
        LocalDateTime fecha = LocalDateTime.of(2027, 3, 6, 17, 10);
        formulario.editar(new EventoDTO(5, "Torneo de Catan", null, null, fecha, null,
                new TipoEventoDTO(3, "Juegos de mesa"), tienda, 7, "Tienda"));

        assertEquals(new DatosEventoDTO("Torneo de Catan", null, null, fecha, null, 3, tienda), formulario.crearDatos());
    }

    private void rellenar() {
        formulario.tituloProperty().set(" Torneo de Catan ");
        formulario.tipoProperty().set(new TipoEventoDTO(3, "Juegos de mesa"));
        formulario.fechaProperty().set(LocalDate.of(2027, 3, 6));
        formulario.horaProperty().set(LocalTime.of(17, 0));
        formulario.lugarProperty().set("Rol&Dados");
        formulario.direccionProperty().set("Calle Mayor 1");
        formulario.ciudadProperty().set("Ciudad Real");
        formulario.setPunto(38.99, -3.93);
    }
}
