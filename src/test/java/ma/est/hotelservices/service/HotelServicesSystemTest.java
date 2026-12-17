
package ma.est.hotelservices.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import static org.junit.jupiter.api.Assertions.*;

class HotelServicesSystemTest {

    @Test
    void parcoursCompletClientEtReception() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService =
                new ReservationService(dispo, notif);
        RechercheService rechercheService = new RechercheService();

        Chambre chambre = new Chambre("CH101", 2);

        Demande demande = new Demande(
                LocalDate.of(2027, 11, 10),
                LocalDate.of(2027, 11, 15), 2);

        // Le client recherche une chambre
        List<Chambre> resultat = rechercheService.rechercher(
                List.of(chambre), demande,
                reservationService.getReservations(), dispo);

        assertEquals(1, resultat.size());

        // Le client C01 réserve la chambre
        Reservation r1 = reservationService.reserver(
                chambre, demande, "C01");

        assertNotNull(r1);

        // Le client C02 ne peut pas réserver la même chambre
        Reservation r2 = reservationService.reserver(
                chambre, demande, "C02");

        assertNull(r2);

        // La réception consulte la réservation
        Reservation consultation = reservationService.consulter(
                r1.getId(), "RECEPTION", true);

        assertNotNull(consultation);

        // La réception annule la réservation
        boolean annulee = reservationService.annuler(
                r1.getId(), "RECEPTION", true);

        assertTrue(annulee);

        // Le client C02 peut maintenant réserver
        Reservation r3 = reservationService.reserver(
                chambre, demande, "C02");

        assertNotNull(r3);
        assertEquals(3, notif.getNotifications().size());
    }

    @Test
    void parcoursClientAvecErreursMetier_puisReservationAlternative() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService =
                new ReservationService(dispo, notif);
        RechercheService rechercheService = new RechercheService();

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);

        List<Chambre> catalogue = List.of(ch101, ch102);

        // Demande avec dates invalides
        Demande demandeInvalide = new Demande(
                LocalDate.of(2027, 12, 15),
                LocalDate.of(2027, 12, 10), 4);

        List<Chambre> resultatInvalide = rechercheService.rechercher(
                catalogue, demandeInvalide,
                reservationService.getReservations(), dispo);

        assertTrue(resultatInvalide.isEmpty());

        // Demande valide pour quatre personnes
        Demande demandeValide = new Demande(
                LocalDate.of(2027, 12, 10),
                LocalDate.of(2027, 12, 15), 4);

        List<Chambre> resultatValide = rechercheService.rechercher(
                catalogue, demandeValide,
                reservationService.getReservations(), dispo);

        assertEquals(1, resultatValide.size());
        assertTrue(resultatValide.contains(ch102));

        // Tentative sur une chambre trop petite
        Reservation reservationRefusee = reservationService.reserver(
                ch101, demandeValide, "C01");

        assertNull(reservationRefusee);

        // Réservation de la chambre adaptée
        Reservation reservationReussie = reservationService.reserver(
                ch102, demandeValide, "C01");

        assertNotNull(reservationReussie);
        assertEquals(1, notif.getNotifications().size());
    }

    @Test
    void performanceRechercheCatalogueVolumineux_moinsDe100ms() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService =
                new ReservationService(dispo, notif);
        RechercheService rechercheService = new RechercheService();

        List<Chambre> catalogue = new ArrayList<>();

        // Création de 500 chambres
        for (int i = 1; i <= 500; i++) {
            catalogue.add(new Chambre(
                    String.format("CH%03d", i), 2));
        }

        Demande demande = new Demande(
                LocalDate.of(2027, 12, 20),
                LocalDate.of(2027, 12, 25), 2);

        // Réservation des 200 premières chambres
        for (int i = 0; i < 200; i++) {
            Reservation reservation = reservationService.reserver(
                    catalogue.get(i), demande, "C" + (i + 1));

            assertNotNull(reservation);
        }

        // Mesure du temps de recherche
        List<Chambre> resultat = assertTimeout(
                Duration.ofMillis(100),
                () -> rechercheService.rechercher(
                        catalogue,
                        demande,
                        reservationService.getReservations(),
                        dispo)
        );

        assertEquals(300, resultat.size());
    }
}
