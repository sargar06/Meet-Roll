package com.meetroll.escritorio.o2viewmodel;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Prueba de la única comprobación del registro (CU-01) que se hace en el escritorio.
 */
class RegistroViewModelTest {

    private final RegistroViewModel registro = new RegistroViewModel(null);

    @Test
    void lasDosContrasenasTienenQueSerIguales() {
        registro.passwordProperty().set("una-contraseña");
        registro.passwordRepetidaProperty().set("una-contraseña");
        assertTrue(registro.coincidenLasContrasenas());

        registro.passwordRepetidaProperty().set("Una-Contraseña");
        assertFalse(registro.coincidenLasContrasenas());
    }
}
