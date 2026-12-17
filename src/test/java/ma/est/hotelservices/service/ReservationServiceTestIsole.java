
package ma.est.hotelservices.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTestIsole {

    @Mock
    private DisponibiliteService mockDispo;

    @Mock
    private NotificationService mockNotification;

    private ReservationService service;

    @BeforeEach
    void setUp() {
        service = new ReservationService(mockDispo, mockNotification);
    }

    @Test
    void reservationReussie_declencheUneNotification() {

        // Arrange
        Chambre chambre = new Chambre("CH101", 2);

        Demande demande = new Demande(
                LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12),
                2
        );

        when(mockDispo.disponible(
                eq(chambre), eq(demande), anyList()
        )).thenReturn(true);

        // Act
        Reservation resultat = service.reserver(
                chambre, demande, "C01"
        );

        // Assert
        assertNotNull(resultat);
        assertEquals("R01", resultat.getId());

        verify(mockNotification).simuler(
                "C01", "Réservation confirmée : R01"
        );
    }
    @Test
    void reservationRefusee_neDeclencheAucuneNotification() {

        Chambre chambre = new Chambre("CH102", 2);

        Demande demande = new Demande(
                LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12),
                2
        );

        when(mockDispo.disponible(
                eq(chambre), eq(demande), anyList()
        )).thenReturn(false);

        Reservation resultat = service.reserver(
                chambre, demande, "C01"
        );

        assertNull(resultat);
        assertTrue(service.getReservations().isEmpty());

        verifyNoInteractions(mockNotification);
    }
    @Test
    void clientInvalide_declencheExceptionSansAppelsExternes() {

        // Arrange
        Chambre chambre = new Chambre("CH103", 2);

        Demande demande = new Demande(
                LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12),
                2
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                service.reserver(chambre, demande, "")
        );

        verifyNoInteractions(mockDispo);
        verifyNoInteractions(mockNotification);
    }
    @Test
    void annulationReussie_declencheNotificationAnnulation() {

        // Arrange
        Chambre chambre = new Chambre("CH101", 2);

        Demande demande = new Demande(
                LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12),
                2
        );

        when(mockDispo.disponible(
                eq(chambre), eq(demande), anyList()
        )).thenReturn(true);

        Reservation reservation = service.reserver(
                chambre, demande, "C01"
        );

        // Act
        boolean resultat = service.annuler(
                reservation.getId(), "C01", false
        );

        // Assert
        assertTrue(resultat);

        verify(mockNotification, times(2))
                .simuler(eq("C01"), anyString());

        verify(mockNotification)
                .simuler(eq("C01"), argThat(
                        message -> message.contains("annulée")
                ));
    }
}
