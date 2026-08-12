package edu.udb.ucacfc.inscripcion;

import edu.udb.ucacfc.academico.Curso;
import edu.udb.ucacfc.academico.CursoRepository;
import edu.udb.ucacfc.academico.Diplomado;
import edu.udb.ucacfc.academico.DiplomadoRepository;
import edu.udb.ucacfc.cliente.Cliente;
import edu.udb.ucacfc.cliente.ClienteRepository;
import edu.udb.ucacfc.shared.exception.CupoExcedidoException;
import edu.udb.ucacfc.shared.exception.OperacionInvalidaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InscripcionServiceImplTest {

    @Mock
    private InscripcionRepository inscripcionRepository;
    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private CursoRepository cursoRepository;
    @Mock
    private DiplomadoRepository diplomadoRepository;

    @InjectMocks
    private InscripcionServiceImpl inscripcionService;

    private Cliente cliente;

    @BeforeEach
    void setUp() {
        cliente = Cliente.builder().id(1L).nombre("Juan Perez").build();
    }

    @Test
    void inscribir_creaInscripcion_cuandoHayCupoDisponibleEnCurso() {
        Curso curso = new Curso();
        curso.setId(10L);
        curso.setNombre("Java Basico");
        curso.setCupoMaximo(20);

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(cursoRepository.findById(10L)).thenReturn(Optional.of(curso));
        when(inscripcionRepository.countByCursoIdAndEstadoIn(eq(10L), any())).thenReturn(5L);
        when(inscripcionRepository.save(any(Inscripcion.class))).thenAnswer(inv -> inv.getArgument(0));

        Inscripcion resultado = inscripcionService.inscribir(1L, 10L, null);

        assertEquals(EstadoInscripcion.PENDIENTE, resultado.getEstado());
        assertEquals(curso, resultado.getCurso());
        assertNull(resultado.getDiplomado());
    }

    @Test
    void inscribir_lanzaCupoExcedido_cuandoElCursoYaEstaLleno() {
        Curso curso = new Curso();
        curso.setId(10L);
        curso.setNombre("Java Basico");
        curso.setCupoMaximo(20);

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(cursoRepository.findById(10L)).thenReturn(Optional.of(curso));
        when(inscripcionRepository.countByCursoIdAndEstadoIn(eq(10L), any())).thenReturn(20L);

        assertThrows(CupoExcedidoException.class, () -> inscripcionService.inscribir(1L, 10L, null));
        verify(inscripcionRepository, never()).save(any());
    }

    @Test
    void inscribir_creaInscripcion_cuandoHayCupoDisponibleEnDiplomado() {
        Diplomado diplomado = new Diplomado();
        diplomado.setId(20L);
        diplomado.setNombre("Diplomado en Gerencia");
        diplomado.setCupoMaximo(15);

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(diplomadoRepository.findById(20L)).thenReturn(Optional.of(diplomado));
        when(inscripcionRepository.countByDiplomadoIdAndEstadoIn(eq(20L), any())).thenReturn(0L);
        when(inscripcionRepository.save(any(Inscripcion.class))).thenAnswer(inv -> inv.getArgument(0));

        Inscripcion resultado = inscripcionService.inscribir(1L, null, 20L);

        assertEquals(diplomado, resultado.getDiplomado());
        assertNull(resultado.getCurso());
    }

    @Test
    void inscribir_lanzaOperacionInvalida_cuandoSeEnvianCursoYDiplomadoALaVez() {
        assertThrows(OperacionInvalidaException.class, () -> inscripcionService.inscribir(1L, 10L, 20L));
        verifyNoInteractions(clienteRepository, cursoRepository, diplomadoRepository, inscripcionRepository);
    }

    @Test
    void inscribir_lanzaOperacionInvalida_cuandoNoSeEnviaNiCursoNiDiplomado() {
        assertThrows(OperacionInvalidaException.class, () -> inscripcionService.inscribir(1L, null, null));
        verifyNoInteractions(clienteRepository, cursoRepository, diplomadoRepository, inscripcionRepository);
    }
}
