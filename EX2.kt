abstract class Vehicule(var immatriculation: String, var marque: String, var modele: String, var kilometrage: Int, var dispo: Boolean = true
) {
    open fun afficherDetails() {
        println("Immatriculation: $immatriculation, Marque: $marque, Modele: $modele, Kilométrage: $kilometrage, Disponible: ${if (dispo) "Oui" else "Non"}")
    }
    fun estDisponible(): Boolean = dispo
    fun marquerIndisponible() { dispo = false }
    fun marquerDisponible() { dispo = true }
    fun mettreAJourKilometrage(km: Int) {
        if (km >= kilometrage) kilometrage = km
        else println("Erreur : le kilométrage ne peut pas diminuer")
    }
}
class Voiture(
    immatriculation: String,
    marque: String,
    modele: String,
    kilometrage: Int,
    dispo: Boolean = true,
    var nombrePortes: Int,
    var typeCarburant: String
) : Vehicule(immatriculation, marque, modele, kilometrage, dispo) {
    override fun afficherDetails() {
        super.afficherDetails()
        println("Nombre de portes: $nombrePortes, Type de carburant: $typeCarburant")
    }
}
class Moto(immatriculation: String, marque: String, modele: String, kilometrage: Int, dispo: Boolean = true, var cylindree: Int)
    : Vehicule(immatriculation, marque, modele, kilometrage, dispo) {
    override fun afficherDetails() {
        super.afficherDetails()
        println("Cylindrée: $cylindree cm³")
    }
}

class Conducteur(var nom: String, var prenom: String, var numeroPermis: String) {
    fun afficherDetails() {
        println("Nom: $nom, Prénom: $prenom, Numéro de permis: $numeroPermis")
    }
}
class Reservation(
    var vehicule: Vehicule,
    var conducteur: Conducteur,
    var dateDebut: String,
    var dateFin: String,
    var kilometrageDebut: Int,
    var kilometrageFin: Int? = null
) {
    fun cloturerReservation(kilometrageRetour: Int) {
        if (kilometrageRetour < kilometrageDebut) println("Erreur : le kilométrage de retour ne peut pas etre inférieur au kilométrage de départ")
        else {
            kilometrageFin = kilometrageRetour
            vehicule.mettreAJourKilometrage(kilometrageRetour)
            vehicule.marquerDisponible()
            println("La reservation est maintenant clôturee")
        }
    }
    fun afficherDetails() {
        println("Vehicule : ${vehicule.marque} ${vehicule.modele} (${vehicule.immatriculation})")
        println("Conducteur : ${conducteur.nom} ${conducteur.prenom}")
        println("Date début : $dateDebut")
        println("Date fin : $dateFin")
        println("Kilometrage debut : $kilometrageDebut km")
        println("Kilometrage fin : ${kilometrageFin ?: "non encore renseigne"}")
    }
}
class VehiculeIndisponibleException(message: String) : Exception(message)
class VehiculeNonTrouveException(message: String) : Exception(message)

class ParcAutomobile { var vehicules = mutableListOf<Vehicule>() ;var reservations = mutableListOf<Reservation>()
    fun ajouterVehicule(vehicule: Vehicule) {
        vehicules.add(vehicule)
        println("Vehicule ajoute : ${vehicule.marque} ${vehicule.modele}")
    }
    fun supprimerVehicule(immatriculation: String) {
        val v = vehicules.find { it.immatriculation == immatriculation }
        if (v != null) vehicules.remove(v)
        else throw VehiculeNonTrouveException("Le vehicule avec l’immatriculation $immatriculation n’a pas trouve")
    }
    fun reserverVehicule(immatriculation: String, conducteur: Conducteur, dateDebut: String, dateFin: String) {
        val v = vehicules.find { it.immatriculation == immatriculation } ?: throw VehiculeNonTrouveException("Le vehicule $immatriculation n’existe pas dans le parc")
        if (!v.estDisponible()) throw VehiculeIndisponibleException("Le vehicule ${v.marque} ${v.modele} n’est pas dispo")
        val r = Reservation(v, conducteur, dateDebut, dateFin, v.kilometrage)
        reservations.add(r)
        v.marquerIndisponible()
        println("reservation effectue pour ${conducteur.nom} ${conducteur.prenom} avec ${v.marque} ${v.modele}.")
    }
    fun afficherVehiculesDisponibles() {
        val disponibles = vehicules.filter { it.estDisponible() }
        if (disponibles.isEmpty()) println("aucun vehicule dispo")
        else disponibles.forEach { it.afficherDetails() }
    }
    fun afficherReservations() {
        if (reservations.isEmpty()) println("aucune réservation trouvee")
        else reservations.forEach { it.afficherDetails() }
    }
}

fun main() {
    val parc = ParcAutomobile()
    val v1 = Voiture("AA-111-AA", "Peugeot", "208", 30000, nombrePortes = 5, typeCarburant = "Essence")
    val v2 = Voiture("BB-222-BB", "Renault", "Clio", 20000, nombrePortes = 5, typeCarburant = "Diesel")
    val m1 = Moto("CC-333-CC", "Yamaha", "MT07", 15000, cylindree = 689)

    parc.ajouterVehicule(v1)
    parc.ajouterVehicule(v2)
    parc.ajouterVehicule(m1)

    val c1 = Conducteur("nasim", "mlukii", "PERM123")
    val c2 = Conducteur("salma", "bennani", "PERM456")

    try {
        parc.reserverVehicule("AA-111-AA", c1, "2025-10-05", "2025-10-10")
        parc.reserverVehicule("AA-111-AA", c2, "2025-10-06", "2025-10-08")
    } catch (e: VehiculeIndisponibleException) {
        println("Erreur : ${e.message}")
    } catch (e: VehiculeNonTrouveException) {
        println("Erreur : ${e.message}")
    }

    try {
        parc.reserverVehicule("ZZ-999-ZZ", c1, "2025-10-07", "2025-10-09")
    } catch (e: VehiculeNonTrouveException) {
        println("Erreur : ${e.message}")
    }

    parc.afficherVehiculesDisponibles()
    parc.afficherReservations()
}