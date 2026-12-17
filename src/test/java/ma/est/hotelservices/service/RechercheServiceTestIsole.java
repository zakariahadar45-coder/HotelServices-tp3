
package ma.est.hotelservices.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RechercheServiceTestIsole {

    @Mock
    private DisponibiliteService mockDispo;

    private final RechercheService service = new RechercheService();

    @Test
    void seuleLaChambreSansConflitEstRetournee() {

        // Arrange
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);

        Demande demande = new Demande(
                LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12),
                2
        );

        when(mockDispo.disponible(eq(ch101), eq(demande), anyList()))
                .thenReturn(false);

        when(mockDispo.disponible(eq(ch102), eq(demande), anyList()))
                .thenReturn(true);

        // Act
        List<Chambre> resultat = service.rechercher(
                List.of(ch101, ch102),
                demande,
                List.of(),
                mockDispo
        );

        // Assert
        assertEquals(1, resultat.size());
        assertEquals("CH102", resultat.get(0).getNumero());
    }
    @Test
    void aucuneChambreDisponible_retourneListeVide() {

        // Arrange
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 3);
        Chambre ch103 = new Chambre("CH103", 4);

        Demande demande = new Demande(
                LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12),
                2
        );

        when(mockDispo.disponible(
                any(Chambre.class), eq(demande), anyList()
        )).thenReturn(false);

        // Act
        List<Chambre> resultat = service.rechercher(
                List.of(ch101, ch102, ch103),
                demande,
                List.of(),
                mockDispo
        );

        // Assert
        assertTrue(resultat.isEmpty());

        verify(mockDispo, times(3))
                .disponible(any(Chambre.class), eq(demande), anyList());
    }
}

