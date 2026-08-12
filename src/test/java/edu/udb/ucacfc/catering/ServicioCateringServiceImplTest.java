package edu.udb.ucacfc.catering;

import edu.udb.ucacfc.shared.exception.OperacionInvalidaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServicioCateringServiceImplTest {

    @Mock
    private ServicioCateringRepository servicioCateringRepository;

    @InjectMocks
    private ServicioCateringServiceImpl servicioCateringService;

    @Test
    void crear_lanzaOperacionInvalida_cuandoElPrecioUnitarioEsNegativo() {
        ServicioCatering servicio = ServicioCatering.builder()
                .tipo(TipoServicioCatering.COFFEE_BREAK).nombre("Coffee break basico")
                .precioUnitario(new BigDecimal("-1.00")).build();

        assertThrows(OperacionInvalidaException.class, () -> servicioCateringService.crear(servicio));
    }

    @Test
    void crear_guardaElServicio_cuandoElPrecioEsValido() {
        ServicioCatering servicio = ServicioCatering.builder()
                .tipo(TipoServicioCatering.ALMUERZO).nombre("Almuerzo ejecutivo")
                .precioUnitario(new BigDecimal("8.50")).build();
        when(servicioCateringRepository.save(any(ServicioCatering.class))).thenAnswer(inv -> inv.getArgument(0));

        ServicioCatering resultado = servicioCateringService.crear(servicio);

        assertEquals("Almuerzo ejecutivo", resultado.getNombre());
    }
}
