
package ma.est.hotelservices.service;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import static org.junit.jupiter.api.Assertions.*;

class RechercheIntegrationTest {

    @Test
    void rechercheExclutChambreReservee_etFiltreParCapacite() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService =
                new ReservationService(dispo, notif);
        RechercheService rechercheService = new RechercheService();

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Chambre ch103 = new Chambre("CH103", 3);

        Demande demandeReservation = new Demande(
                LocalDate.of(2027, 9, 10),
                LocalDate.of(2027, 9, 15), 2);

        Demande demandeRecherche = new Demande(
                LocalDate.of(2027, 9, 10),
                LocalDate.of(2027, 9, 15), 4);

        Reservation reservation = reservationService.reserver(
                ch101, demandeReservation, "C01");

        assertNotNull(reservation);

        List<Chambre> resultat = rechercheService.rechercher(
                Arrays.asList(ch101, ch102, ch103),
                demandeRecherche,
                reservationService.getReservations(),
                dispo);

        assertEquals(1, resultat.size());
        assertTrue(resultat.contains(ch102));
        assertFalse(resultat.contains(ch101));
        assertFalse(resultat.contains(ch103));
    }

    @Test
    void annulationReintegreLaChambreDansLaRecherche() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService =
                new ReservationService(dispo, notif);
        RechercheService rechercheService = new RechercheService();

        Chambre chambre = new Chambre("CH101", 2);

        Demande demande = new Demande(
                LocalDate.of(2027, 10, 10),
                LocalDate.of(2027, 10, 15), 2);

        Reservation reservation = reservationService.reserver(
                chambre, demande, "C01");

        assertNotNull(reservation);

        List<Chambre> avantAnnulation = rechercheService.rechercher(
                List.of(chambre), demande,
                reservationService.getReservations(), dispo);

        assertTrue(avantAnnulation.isEmpty());

        boolean annulee = reservationService.annuler(
                reservation.getId(), "C01", false);

        assertTrue(annulee);

        List<Chambre> apresAnnulation = rechercheService.rechercher(
                List.of(chambre), demande,
                reservationService.getReservations(), dispo);

        assertEquals(1, apresAnnulation.size());
        assertTrue(apresAnnulation.contains(chambre));
    }
}
