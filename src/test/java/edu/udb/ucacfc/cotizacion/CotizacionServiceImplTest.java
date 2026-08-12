package edu.udb.ucacfc.cotizacion;

import edu.udb.ucacfc.cliente.Cliente;
import edu.udb.ucacfc.cliente.ClienteRepository;
import edu.udb.ucacfc.shared.exception.OperacionInvalidaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CotizacionServiceImplTest {

    @Mock
    private CotizacionRepository cotizacionRepository;
    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private CotizacionServiceImpl cotizacionService;

    @Test
    void crear_lanzaOperacionInvalida_cuandoElTotalEsNegativo() {
        Cotizacion cotizacion = Cotizacion.builder()
                .cliente(Cliente.builder().id(1L).build())
                .tipo(TipoCotizacion.ALQUILER_ESPACIO)
                .total(new BigDecimal("-50.00")).build();

        assertThrows(OperacionInvalidaException.class, () -> cotizacionService.crear(cotizacion));
    }

    @Test
    void crear_dejaLaCotizacionEnEstadoPendiente_cuandoLosDatosSonValidos() {
        Cliente cliente = Cliente.builder().id(1L).nombre("Empresa Y").build();
        Cotizacion cotizacion = Cotizacion.builder()
                .cliente(Cliente.builder().id(1L).build())
                .tipo(TipoCotizacion.CATERING)
                .total(new BigDecimal("300.00")).build();

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(cotizacionRepository.save(any(Cotizacion.class))).thenAnswer(inv -> inv.getArgument(0));

        Cotizacion resultado = cotizacionService.crear(cotizacion);

        assertEquals(EstadoCotizacion.PENDIENTE, resultado.getEstado());
        assertNotNull(resultado.getFechaSolicitud());
    }

    @Test
    void cambiarEstado_actualizaElEstadoDeLaCotizacion() {
        Cotizacion existente = Cotizacion.builder().id(1L).estado(EstadoCotizacion.PENDIENTE).build();
        when(cotizacionRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(cotizacionRepository.save(any(Cotizacion.class))).thenAnswer(inv -> inv.getArgument(0));

        Cotizacion resultado = cotizacionService.cambiarEstado(1L, EstadoCotizacion.APROBADA);

        assertEquals(EstadoCotizacion.APROBADA, resultado.getEstado());
    }
}
