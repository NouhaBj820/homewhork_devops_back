package tn.esprit.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.EquipeServiceImpl;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EquipeServiceImplTest {

    private EquipeRepository equipeRepository;
    private EquipeServiceImpl service;

    @BeforeEach
    void setUp() {
        equipeRepository = mock(EquipeRepository.class);
        EntrepriseRepository entrepriseRepository =
                mock(EntrepriseRepository.class);
        ProjetRepository projetRepository =
                mock(ProjetRepository.class);

        service = new EquipeServiceImpl(
                equipeRepository,
                entrepriseRepository,
                projetRepository
        );
    }

    @Test
    void getEquipeByIdRetourneEquipeExistante() {
        Equipe equipe = mock(Equipe.class);
        when(equipeRepository.findById(1L))
                .thenReturn(Optional.of(equipe));

        assertSame(equipe, service.getEquipeById(1L));
    }

    @Test
    void getEquipeByIdRetourneNullSiAbsente() {
        when(equipeRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertNull(service.getEquipeById(99L));
    }

    @Test
    void deleteEquipeSupprimeParIdentifiant() {
        service.deleteEquipe(1L);

        verify(equipeRepository).deleteById(1L);
    }
}
