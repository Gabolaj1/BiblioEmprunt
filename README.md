# BiblioEmprunt — bibliothèque de livres empruntables (Android / Kotlin / Compose)

Application téléphone **et** tablette : on parcourt un catalogue de livres (API Google Books),
on crée des profils (Room, CRUD) et on emprunte / rend des livres.

## Ouvrir et lancer

1. Android Studio (Ladybug 2024.2 ou plus récent) → **Open** → choisir ce dossier `BiblioEmprunt`.
2. Laisser Gradle se synchroniser (connexion Internet requise la première fois).
3. Lancer sur un émulateur *Pixel* (téléphone) puis *Pixel Tablet* (tablette) pour voir l'adaptation.

> Si Android Studio propose de mettre à jour AGP/Gradle, vous pouvez accepter.

## Tests

- **Tests ViewModel** (JVM, rapides) : clic droit sur `app/src/test` → *Run Tests*
  - `CatalogViewModelTest`, `ProfileViewModelsTest`, `BookDetailViewModelTest`
- **Tests de navigation** (émulateur requis) : `app/src/androidTest/.../NavigationTest.kt`
- **Tests du contenu des écrans** (émulateur requis) : `app/src/androidTest/.../ScreenContentTest.kt`

## Où est chaque exigence du projet ?

| # | Exigence | Où dans le code |
|---|----------|-----------------|
| 1 | Thème propre (couleurs) | `ui/theme/Color.kt` (palette claire + sombre), `Type.kt` (polices serif), `Theme.kt` |
| 2 | NavController, ≥ 3 écrans | `ui/navigation/` : 5 écrans (Catalogue, Détail, Emprunts, Profils, Formulaire de profil) |
| 3 | Architecture ViewModel | `ui/*/…ViewModel.kt` + `data/` (dépôts) + `AppViewModelProvider` ; écrans sans état (`…Content`) |
| 4 | Téléphone / tablette | `ui/navigation/BiblioApp.kt` : barre en bas (Compact) ↔ rail latéral (Medium/Expanded) ; grilles adaptatives ; détail en 2 colonnes sur tablette |
| 5 | 3 ensembles de tests | `src/test` (ViewModel), `NavigationTest`, `ScreenContentTest` |
| 6 | API | `data/remote/BooksApi.kt` (Retrofit + kotlinx.serialization → Google Books) |
| 7 | Room + CRUD de profil | `data/local/` (entités, DAO, base) ; `ui/profiles/` : nom, photo, rôle |

## Fonctionnalités

- **Catalogue** : recherche par titre/auteur via l'API, couvertures, états chargement/erreur/réessayer.
- **Détail** : description, bouton *Emprunter* → choix du profil emprunteur ; un livre déjà emprunté est bloqué.
- **Emprunts** : liste, date de retour (14 jours), mention *En retard*, bouton *Rendre*.
- **Profils (CRUD)** : créer, modifier, supprimer (avec confirmation) ; photo prise dans la galerie
  (copiée dans le stockage interne) ; rôle Lecteur / Bibliothécaire / Administrateur.
  Supprimer un profil supprime ses emprunts (clé étrangère en cascade).

## Utiliser l'API STM de LÉA à la place (ou en plus)

Toute la couche réseau est isolée : il suffit de remplacer `BooksApi.kt` (interface Retrofit + DTO)
et la conversion `toBook()` dans `BooksRepository.kt`, ainsi que `BASE_URL` dans `AppContainer.kt`.
Les écrans et ViewModels n'ont pas à changer.
