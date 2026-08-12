package edu.udb.ucacfc.catering;

import edu.udb.ucacfc.cliente.Cliente;
import edu.udb.ucacfc.cliente.ClienteRepository;
import edu.udb.ucacfc.shared.exception.OperacionInvalidaException;
import edu.udb.ucacfc.shared.exception.RecursoNoEncontradoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SolicitudCateringServiceImplTest {

    @Mock
    private SolicitudCateringRepository solicitudCateringRepository;
    @Mock
    private ServicioCateringRepository servicioCateringRepository;
    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private SolicitudCateringServiceImpl solicitudCateringService;

    @Test
    void solicitar_lanzaOperacionInvalida_cuandoLosAsistentesSonCeroONegativo() {
        SolicitudCatering solicitud = new SolicitudCatering();
        solicitud.setCliente(Cliente.builder().id(1L).build());
        solicitud.setServicio(ServicioCatering.builder().id(1L).build());
        solicitud.setNumeroAsistentes(0);

        assertThrows(OperacionInvalidaException.class, () -> solicitudCateringService.solicitar(solicitud));
    }

    @Test
    void solicitar_lanzaRecursoNoEncontrado_cuandoElClienteNoExiste() {
        SolicitudCatering solicitud = new SolicitudCatering();
        solicitud.setCliente(Cliente.builder().id(1L).build());
        solicitud.setServicio(ServicioCatering.builder().id(1L).build());
        solicitud.setNumeroAsistentes(20);
        when(clienteRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> solicitudCateringService.solicitar(solicitud));
    }

    @Test
    void solicitar_creaLaSolicitudEnEstadoPendiente_cuandoTodoEsValido() {
        Cliente cliente = Cliente.builder().id(1L).nombre("Empresa X").build();
        ServicioCatering servicio = ServicioCatering.builder().id(1L).nombre("Coffee break").build();

        SolicitudCatering solicitud = new SolicitudCatering();
        solicitud.setCliente(Cliente.builder().id(1L).build());
        solicitud.setServicio(ServicioCatering.builder().id(1L).build());
        solicitud.setNumeroAsistentes(25);
        solicitud.setFecha(LocalDate.of(2026, 9, 15));
        solicitud.setHora(LocalTime.of(9, 0));
        solicitud.setLugar("Salon Principal");

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(servicioCateringRepository.findById(1L)).thenReturn(Optional.of(servicio));
        when(solicitudCateringRepository.save(any(SolicitudCatering.class))).thenAnswer(inv -> inv.getArgument(0));

        SolicitudCatering resultado = solicitudCateringService.solicitar(solicitud);

        assertEquals(EstadoSolicitudCatering.PENDIENTE, resultado.getEstado());
    }
}
