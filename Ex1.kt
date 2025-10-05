open class Personne(var nom: String, var prenom: String, var email: String) {
    open fun afficherInfos() {
        println("Nom: $nom, Prénom: $prenom, Email: $email")
    }
}
class Livre(val titre: String, val auteur: String, val isbn: String, var nbrExmpl: Int) {
    fun afficherDetails() {
        println("Titre: $titre, Auteur: $auteur, ISBN: $isbn, Exemplaires: $nbrExmpl")
    }
    fun disponiblePourEmprunt(): Boolean {
        return nbrExmpl > 0
    }
    fun mettreAJourStock(nvStock: Int) {
        nbrExmpl = if (nvStock < 0) 0 else nvStock
    }
}
class Emprunt(val user: Utilisateur, val liv: Livre, val dateEmprunt: String, var dateRetour: String? = null) {
    fun afficherDetails() {
        println("Livre: ${liv.titre}, Emprunte par: ${user.nom}, Le: $dateEmprunt, Retour:${dateRetour ?:"Pas encore"}")
    }
    fun retournerLivre(date: String) {
        dateRetour = date
        liv.mettreAJourStock(liv.nbrExmpl + 1)
        println("${user.nom} a retourne le livre '${liv.titre}' le $date.")
    }
}

class Utilisateur(nom: String, prenom: String, email: String, var idUtilisateur: Int) : Personne(nom, prenom, email) {
    val emprunts = mutableListOf<Emprunt>()
    fun emprunterLivre(lvr: Livre, dateEmprunt: String) {
        if (lvr.disponiblePourEmprunt()) {
            val emprunt = Emprunt(this, lvr, dateEmprunt)
            emprunts.add(emprunt)
            lvr.mettreAJourStock(lvr.nbrExmpl - 1)
            println("$nom a emprunté le livre '${lvr.titre}' le $dateEmprunt.")
        } else {
            println("Le livre '${lvr.titre}' n'a pas dispo")
        }
    }
    fun afficherEmprunts() {
        if (emprunts.isEmpty()) {
            println("aucun emprunt")
        } else {
            for (e in emprunts) {
                e.afficherDetails()
            }
        }
    }
}
abstract class GestionBibliotheque {
    val users = mutableListOf<Utilisateur>()
    val livres = mutableListOf<Livre>()

    abstract fun ajouterUtilisateur(utilisateur: Utilisateur)
    abstract fun ajouterLivre(livre: Livre)
    abstract fun afficherTousLesLivres()
}

class Bibliotheque : GestionBibliotheque() {
    override fun ajouterUtilisateur(utilisateur: Utilisateur) {
        users.add(utilisateur)
        println("Utilisateur '${utilisateur.nom}' ajoute a biblio")
    }
    override fun ajouterLivre(livre: Livre) {
        livres.add(livre)
        println("Livre '${livre.titre}' ajoutee à biblio")
    }
    override fun afficherTousLesLivres() {
        for (l in livres) {
            l.afficherDetails()
        }
    }
    fun rechercherLivreParTitre(titre: String): Livre? {
        return livres.find { it.titre.equals(titre, ignoreCase = true) }
    }
}

fun main() {
    val biblio = Bibliotheque()

    val livre1 = Livre("2000", "Mouad blhend", "1000", 3)
    val livre2 = Livre("livreTIT", "saif", "10001", 2)

    biblio.ajouterLivre(livre1)
    biblio.ajouterLivre(livre2)

    val user1 = Utilisateur("Hassan", "Eddryouch", "hassan@gmail.com", 1)
    val user2 = Utilisateur("Sara", "Benali", "sara@gmail.com", 2)

    biblio.ajouterUtilisateur(user1)
    biblio.ajouterUtilisateur(user2)

    biblio.afficherTousLesLivres()

    user1.emprunterLivre(livre1, "05/10/2025")

    user2.emprunterLivre(livre2, "06/10/2025")

    user1.afficherEmprunts()
    user2.afficherEmprunts()

    val empruntRetour = user1.emprunts[0]
    empruntRetour.retournerLivre("10/10/2025")
    biblio.afficherTousLesLivres()
}



