package com.meetroll.escritorio.o2viewmodel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.meetroll.escritorio.o0dto.EventoDTO;
import com.meetroll.escritorio.o0dto.FichaDTO;
import com.meetroll.escritorio.o0dto.LugarDTO;
import com.meetroll.escritorio.o0dto.TipoEventoDTO;
import com.meetroll.escritorio.o0dto.UsuarioDTO;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de la ficha: el texto del aforo y cuándo se puede pulsar «Unirme al evento» (CU-08).
 */
class FichaViewModelTest {

    private static final int ID_ORGANIZADOR = 7;

    private final FichaViewModel viewModel = new FichaViewModel(null);
    private final UsuarioDTO ana = new UsuarioDTO(1, "Ana", "ana@correo.es", false);
    private final UsuarioDTO organizador = new UsuarioDTO(ID_ORGANIZADOR, "Tienda", "tienda@correo.es", true);
    private final LocalDateTime manana = LocalDateTime.now().plusDays(1);

    @Test
    void escribeElAforo() {
        viewModel.fichaProperty().set(ficha(manana, 30, 24, false));
        assertEquals("Aforo: 24 / 30 inscritos", viewModel.textoAforo());

        viewModel.fichaProperty().set(ficha(manana, null, 1, false));
        assertEquals("Sin límite de plazas (1 inscrito)", viewModel.textoAforo());
    }

    @Test
    void sePuedeUnirSiQuedanPlazas() {
        viewModel.fichaProperty().set(ficha(manana, 30, 29, false));

        assertNull(viewModel.motivoParaNoUnirse(ana));
        assertNull(viewModel.motivoParaNoUnirse(null)); // sin sesión: el botón lleva a iniciarla
    }

    @Test
    void noSePuedeUnirConElAforoCompleto() {
        viewModel.fichaProperty().set(ficha(manana, 30, 30, false));

        assertEquals("El aforo está completo", viewModel.motivoParaNoUnirse(ana));
    }

    @Test
    void noSePuedeUnirDosVeces() {
        viewModel.fichaProperty().set(ficha(manana, 30, 30, true));

        assertEquals("Ya estás inscrito en este evento", viewModel.motivoParaNoUnirse(ana));
    }

    @Test
    void noSePuedeUnirAUnEventoQueHaEmpezado() {
        viewModel.fichaProperty().set(ficha(LocalDateTime.now().minusMinutes(1), 30, 0, false));

        assertEquals("El evento ya ha empezado", viewModel.motivoParaNoUnirse(ana));
    }

    @Test
    void elOrganizadorNoSeUneASuEvento() {
        viewModel.fichaProperty().set(ficha(manana, null, 0, false));

        assertEquals("Este evento lo organizas tú", viewModel.motivoParaNoUnirse(organizador));
    }

    private FichaDTO ficha(LocalDateTime fecha, Integer aforo, long inscritos, boolean inscrito) {
        EventoDTO evento = new EventoDTO(5, "Torneo de Catan", null, null, fecha, aforo,
                new TipoEventoDTO(3, "Juegos de mesa"),
                new LugarDTO("Rol&Dados", "Calle Mayor 1", "Ciudad Real", 38.99, -3.93),
                ID_ORGANIZADOR, "Tienda");
        return new FichaDTO(evento, inscritos, inscrito);
    }
}
