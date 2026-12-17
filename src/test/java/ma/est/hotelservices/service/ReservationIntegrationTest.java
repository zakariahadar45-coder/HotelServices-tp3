package ma.est.hotelservices.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;

import static org.junit.jupiter.api.Assertions.*;

class ReservationIntegrationTest {

    @Test
    void conflitEntreDeuxClients_bloqueLaSecondeReservation() {

        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();

        ReservationService reservationService =
                new ReservationService(dispo, notif);

        Chambre chambre = new Chambre("CH101", 2);

        Demande demandeC01 = new Demande(
                LocalDate.of(2027, 7, 10),
                LocalDate.of(2027, 7, 15),
                2
        );

        Demande demandeC02 = new Demande(
                LocalDate.of(2027, 7, 12),
                LocalDate.of(2027, 7, 14),
                2
        );

        // Act
        Reservation r1 = reservationService.reserver(
                chambre, demandeC01, "C01"
        );

        Reservation r2 = reservationService.reserver(
                chambre, demandeC02, "C02"
        );

        // Assert
        assertNotNull(r1);
        assertNull(r2);

        assertEquals(1, reservationService.getReservations().size());
        assertEquals(1, notif.getNotifications().size());
    }
    @Test
    void annulationLibereLaChambre_pourUnAutreClient() {

        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();

        ReservationService reservationService =
                new ReservationService(dispo, notif);

        Chambre chambre = new Chambre("CH101", 2);

        Demande demandeC01 = new Demande(
                LocalDate.of(2027, 7, 10),
                LocalDate.of(2027, 7, 15),
                2
        );

        Demande demandeC02 = new Demande(
                LocalDate.of(2027, 7, 12),
                LocalDate.of(2027, 7, 14),
                2
        );

        // Act
        Reservation r1 = reservationService.reserver(
                chambre, demandeC01, "C01"
        );

        Reservation r2AvantAnnulation = reservationService.reserver(
                chambre, demandeC02, "C02"
        );

        boolean annulee = reservationService.annuler(
                r1.getId(), "C01", false
        );

        Reservation r2ApresAnnulation = reservationService.reserver(
                chambre, demandeC02, "C02"
        );

        // Assert
        assertNotNull(r1);
        assertNull(r2AvantAnnulation);
        assertTrue(annulee);
        assertNotNull(r2ApresAnnulation);

        long reservationsActives = reservationService.getReservations()
                .stream()
                .filter(r -> r.getStatut() != StatutReservation.ANNULEE)
                .count();

        assertEquals(1, reservationsActives);
        assertEquals("C02", reservationService.getReservations()
                .stream()
                .filter(r -> r.getStatut() != StatutReservation.ANNULEE)
                .findFirst()
                .get()
                .getIdClient());
        assertEquals(3, notif.getNotifications().size());
    }
    @Test
    void consultationClient_filtreUniquementSesReservations() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService =
                new ReservationService(dispo, notif);

        Chambre chambre1 = new Chambre("CH101", 2);
        Chambre chambre2 = new Chambre("CH102", 2);

        Demande demande1 = new Demande(
                LocalDate.of(2027, 8, 1),
                LocalDate.of(2027, 8, 5), 2);

        Demande demande2 = new Demande(
                LocalDate.of(2027, 8, 6),
                LocalDate.of(2027, 8, 10), 2);

        Reservation r1 = reservationService.reserver(chambre1, demande1, "C01");
        Reservation r2 = reservationService.reserver(chambre2, demande1, "C01");
        Reservation r3 = reservationService.reserver(chambre1, demande2, "C02");

        assertNotNull(r1);
        assertNotNull(r2);
        assertNotNull(r3);

        assertNotNull(reservationService.consulter(r1.getId(), "C01", false));
        assertNotNull(reservationService.consulter(r2.getId(), "C01", false));
        assertNull(reservationService.consulter(r3.getId(), "C01", false));

        assertNotNull(reservationService.consulter(r3.getId(), "C02", false));
        assertEquals(3, reservationService.getReservations().size());
    }
}