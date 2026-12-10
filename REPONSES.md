# TP3 : du Servlet au MVC

## Question 1 : Pourquoi un `forward` quand le login échoue, mais un `sendRedirect` quand il réussit ?

Quand le login échoue, on utilise un **forward** vers `login.jsp`. Le forward garde la même requête, donc on peut envoyer l'attribut `erreur` et le login saisi avec `req.setAttribute`. Le formulaire est ré-affiché avec le message d'erreur et l'utilisateur n'a pas besoin de retaper son login.

Quand le login réussit, on utilise un **sendRedirect** vers `/dashboard`. Le navigateur fait alors une nouvelle requête GET et l'URL change. Si on utilisait un forward, l'URL resterait `/login` et si l'utilisateur appuie sur F5, le navigateur renverrait le formulaire POST avec le mot de passe. Avec le redirect, on évite ce problème.

## Question 2 : Que se passe-t-il si l'utilisateur appuie sur F5 juste après avoir ajouté un produit ?

**(a) Si `doPost` fait un forward vers la liste :**
L'URL reste `/produits` et la dernière requête du navigateur est le POST. Quand on appuie sur F5, le navigateur renvoie le même POST et le produit est ajouté une deuxième fois. On a donc un doublon.

**(b) Si `doPost` fait un redirect :**
Le serveur répond avec une redirection et le navigateur fait un nouveau GET sur `/produits`. La dernière requête est donc un GET. Avec F5, on recharge seulement la liste et rien n'est ajouté une deuxième fois.

Ce pattern s'appelle **PRG** (Post / Redirect / Get).

## Question 3 : Que se passe-t-il avec `${produit.nom}` et avec `<c:out>` si le nom est `<script>alert('XSS')</script>` ?

**Avec `${produit.nom}` :**
Le texte est mis directement dans la page HTML. Le navigateur le prend pour une vraie balise `<script>` et il exécute le code : la boîte d'alerte s'affiche. C'est une faille **XSS** (Cross-Site Scripting). Un pirate pourrait utiliser cette faille pour voler la session d'un autre utilisateur par exemple.

**Avec `<c:out value="${produit.nom}"/>` :**
`c:out` remplace les caractères spéciaux (par exemple `<` devient `&lt;`). Le navigateur affiche donc simplement le texte `<script>alert('XSS')</script>` et il ne l'exécute pas.

**Conclusion :** il faut toujours échapper les données saisies par l'utilisateur avant de les afficher, avec `<c:out>` ou `${fn:escapeXml(...)}`.

## Question 4 : Quel est l'avantage du filtre par rapport à la vérification dans chaque servlet ? Deux autres usages des filtres ?

**Avantage :**
Avec le filtre, la vérification de la session est écrite à un seul endroit (`AuthFilter`). Sans filtre, on doit recopier le même test `if (user == null)` dans chaque servlet protégée, donc le code est répété. Si on oublie le test dans une servlet, la page n'est plus protégée. Avec le filtre, il suffit d'ajouter l'URL dans `urlPatterns`, et les servlets s'occupent seulement de leur travail de contrôleur.

**Deux autres usages classiques des filtres :**
1. **L'encodage** : appliquer `setCharacterEncoding("UTF-8")` à toutes les requêtes.
2. **Les logs** : enregistrer chaque requête (URL, méthode, durée).

---

# TP4 : Persistance JDBC

## Question 1 : Quelles classes avez-vous modifiées depuis le TP 3, et lesquelles sont restées identiques ? Qu'est-ce que cela montre sur l'intérêt du MVC et de l'interface DAO ?

**Classes modifiées :**
- `ProduitDAO` (la `Map` du TP3) a été transformée en `ProduitDaoMemoire`, qui implémente la nouvelle interface `ProduitDao`.
- `AppInitListener` : une seule ligne change pour choisir l'implémentation (`new ProduitDaoJdbc()` à la place de `new ProduitDaoMemoire()`). Il enregistre aussi le `VenteDao`.
- `ProduitServlet` : elle utilise maintenant le type `ProduitDao` (l'interface) au lieu d'une classe concrète, elle transmet le paramètre `tri`, et elle attrape `ContrainteException` pour afficher un message flash.
- `AuthFilter` : on a seulement ajouté `/ventes` dans `urlPatterns`.
- `list.jsp` : ajout de la liste déroulante de tri et du formulaire « Vendre ».
- `web.xml` (déclaration de `erreur-bd.jsp`) et `pom.xml` (pilote MySQL).

**Classes ajoutées :** `ProduitDao`, `ProduitDaoJdbc`, `FabriqueConnexion`, `DonneesException`, `ContrainteException`, `VenteDao`, `VenteDaoJdbc`, `StockInsuffisantException`, `VenteServlet` et `erreur-bd.jsp`.

**Classes restées identiques :** le modèle `Produit`, `LoginServlet`, `LogoutServlet`, `DashboardServlet`, ainsi que `login.jsp`, `form.jsp`, `dashboard.jsp` et `header.jsp`.

**Ce que cela montre :** passer d'une `Map` en mémoire à MySQL n'a touché que la couche modèle (le DAO). Les JSP (la vue) et la logique HTTP du contrôleur n'ont presque pas changé. Grâce à l'interface `ProduitDao`, le contrôleur ne connaît pas l'implémentation : on peut changer de technologie de stockage en modifiant une seule ligne dans `AppInitListener`, et revenir à la version mémoire aussi facilement. Le découpage MVC et l'interface DAO limitent donc l'impact d'un changement et rendent l'application plus facile à maintenir et à tester.

## Question 2 : Pourquoi ne peut-on pas écrire `ORDER BY ?` ? Comment avez-vous empêché l'injection par le paramètre `tri` ? Testez la recherche `' OR '1'='1` et expliquez le résultat.

**Pourquoi `ORDER BY ?` est impossible :**
Un `?` d'un `PreparedStatement` ne peut remplacer qu'une **valeur** (un littéral). Il est envoyé séparément et traité comme une donnée, jamais comme un élément de la syntaxe SQL. Un nom de colonne ou un sens de tri (`ASC`/`DESC`) fait partie de la structure de la requête, qui est analysée avant la liaison des paramètres. Avec `ORDER BY ?`, MySQL trierait selon une chaîne constante, ce qui ne trie rien.

**Comment l'injection par `tri` est évitée :**
On n'insère jamais le paramètre `tri` dans le SQL. La méthode `clauseTri(tri)` utilise une **liste blanche** : un `switch` qui accepte seulement `nom`, `prix`, `prix_desc` et `stock`, et qui renvoie une clause écrite en dur dans le code (par exemple `prix DESC, id ASC`). Toute autre valeur, comme `nom;DROP TABLE produit`, tombe dans le cas `default` et donne le tri par nom. Le texte envoyé par l'utilisateur n'arrive donc jamais dans la requête.

**Test de la recherche `' OR '1'='1` :**
Le mot-clé est passé par `ps.setString(1, "%" + motCle + "%")`. MySQL le traite comme une simple chaîne de caractères à chercher dans `nom`, et non comme du SQL. La requête cherche donc les produits dont le nom contient littéralement le texte `' OR '1'='1`. Aucun produit ne correspond : la liste est vide (« Aucun produit. ») et aucune table n'est touchée. Le test `/produits?tri=nom;DROP TABLE produit` n'a pas d'effet non plus, grâce à la liste blanche.

## Question 3 : Mettez temporairement une faute dans le nom de la table de l'INSERT (`ventes` au lieu de `vente`) puis faites une vente. Que devient le stock (a) avec la transaction, (b) si vous supprimez `setAutoCommit(false)` ? Concluez.

Dans les deux cas, l'`UPDATE` du stock s'exécute en premier, puis l'`INSERT` échoue avec une `SQLException` (la table `ventes` n'existe pas).

**(a) Avec la transaction (`setAutoCommit(false)`) :**
L'erreur est attrapée, `rollback()` est appelé et l'`UPDATE` est annulé. Le **stock reste inchangé** (par exemple 5 pour le Laptop) et il n'y a aucune ligne dans `vente`. La base reste cohérente. L'utilisateur voit la page `erreur-bd.jsp`.

**(b) Sans `setAutoCommit(false)` :**
Chaque instruction est validée immédiatement (autocommit). L'`UPDATE` est déjà enregistré quand l'`INSERT` échoue : le **stock a diminué** (5 devient 3 pour une vente de 2) mais **aucune vente n'est enregistrée**. Il manque des produits sans trace de vente : la base est incohérente.

**Conclusion :** deux écritures qui doivent réussir ou échouer ensemble doivent être dans une **transaction** sur une seule connexion (`setAutoCommit(false)`, puis `commit()` ou `rollback()`). Cela garantit l'atomicité : tout est enregistré, ou rien du tout.

## Question 4 : Pourquoi recopier le prix unitaire dans la table `vente` plutôt que de le relire dans `produit` au moment d'afficher une vente ?

Le prix d'un produit peut changer avec le temps. La table `vente` est un **historique** : elle doit garder le prix payé **au moment de la vente**. Si on relisait le prix dans `produit`, une modification du prix changerait aussi les ventes passées : les totaux et l'historique deviendraient faux (par exemple une vente à 9500 DH s'afficherait à un autre prix). Si le produit est modifié, la vente reste exacte. Recopier le prix, c'est garder une **photo** des données au moment de la transaction, ce qui est nécessaire pour la comptabilité et pour l'intégrité de l'historique.


# TP5 : Couche métier avec EJB

## Question 1 : Que se passerait-il si `ProduitServlet` faisait `new CatalogueService()` au lieu d'utiliser `@EJB` ?

Un EJB doit toujours être obtenu **auprès du conteneur** (par `@EJB` ou par JNDI). Avec `new CatalogueService()`, on crée un simple objet Java ordinaire, que le conteneur ne connaît pas. Il ne bénéficie d'aucun de ses services :

- **Pas d'injection** : les champs `@Inject private ProduitDao produitDao` et `@Inject private VenteDao venteDao` restent à `null`. Dès le premier appel à `lister(...)`, on obtient une `NullPointerException`.
- **Pas de transaction déclarative** : `@Stateless` et `@TransactionAttribute` ne sont interprétés que par le **proxy** que le conteneur place devant le bean. Sans proxy, aucune transaction JTA n'est démarrée, ni validée, ni annulée. Chaque appel de DAO se retrouverait en auto-commit sur sa propre connexion.
- **Pas de gestion du cycle de vie** : le conteneur ne gère ni le pool d'instances, ni la sécurité, ni la concurrence, ni les exceptions système.

Avec `@EJB`, la servlet reçoit une **référence (un proxy)** vers un bean géré. Chaque appel passe par le conteneur, qui injecte les dépendances et ouvre la transaction. C'est ce qui permet à la couche service de fonctionner.

## Question 2 : Comparez `VenteDaoJdbc.vendre` du TP 4 et `VenteService.vendre`. Où sont passés `commit` et `rollback` ? Les deux DAO ouvrent chacun leur propre connexion : pourquoi sont-ils pourtant dans la même transaction ?

**Où sont passés `commit` et `rollback` :** dans le TP 4, la méthode gérait tout à la main : `setAutoCommit(false)`, puis `commit()` si tout allait bien, et `rollback()` dans le `catch`, avec une seule connexion. Dans `VenteService.vendre`, il n'y a plus **aucune** ligne de ce genre. Le conteneur le fait à notre place, à travers le comportement par défaut d'un EJB, `TransactionAttribute.REQUIRED` :

- à l'entrée de `vendre`, il **démarre** une transaction JTA ;
- à la sortie normale de la méthode, il fait le **commit** ;
- si une exception qui annule la transaction sort de la méthode (`StockInsuffisantException`, qui hérite de `RegleMetierException` annotée `@ApplicationException(rollback = true)`, ou toute exception système), il fait le **rollback**.

Le code métier se limite à la règle : « diminuer le stock, sinon lever `StockInsuffisantException`, puis enregistrer la vente ».

**Pourquoi les deux DAO sont dans la même transaction :** la `DataSource` `jdbc/boutique` est déclarée avec `JtaManaged = true`, donc elle est **gérée par le serveur** et connaît les transactions JTA. Quand un DAO appelle `dataSource.getConnection()` pendant une transaction en cours, le conteneur ne renvoie pas une connexion indépendante : il fournit une connexion **associée à la transaction courante** du thread. Les deux DAO (`ProduitDaoJdbc.diminuerStock` et `VenteDaoJdbc.enregistrer`) travaillent donc dans la même transaction, même si chacun appelle `getConnection()`. Le `close()` du try-with-resources ne valide rien : il rend seulement la connexion au conteneur, et c'est le commit de la transaction JTA qui valide les deux écritures ensemble.

Avec `DriverManager` (TP 4), chaque `getConnection()` créait une connexion physique indépendante, hors de portée du conteneur. C'est pourquoi la `DataSource` doit venir du serveur.

## Question 3 : Retirez temporairement `@ApplicationException` de `RegleMetierException` puis tentez une vente impossible. Quelle exception la servlet reçoit-elle ? Que se passerait-il si `StockInsuffisantException` était une exception vérifiée (`extends Exception`) non annotée, au moment de commander un panier de plusieurs produits ?

**Sans `@ApplicationException` :** `RegleMetierException` est une `RuntimeException` sans annotation, donc le conteneur la traite comme une **exception système**. Il fait un rollback, **détruit l'instance** du bean et ne transmet pas l'exception telle quelle : il l'**enveloppe dans une `jakarta.ejb.EJBException`** (l'exception d'origine est dans la cause). La servlet reçoit donc une `EJBException`. Son `catch (RegleMetierException e)` ne l'attrape plus, ce qui donne une erreur 500 au lieu du message « stock insuffisant ». On voit que `@ApplicationException` sert à dire au conteneur : « ceci est une erreur métier, transmets-la telle quelle au client, et annule (`rollback = true`) la transaction ».

**Avec une exception vérifiée non annotée :** par défaut, une exception **vérifiée** est une *application exception* qui **ne provoque pas de rollback**. Dans la commande d'un panier de plusieurs produits :

1. `commander()` ouvre la transaction et `vendre` réussit pour le premier produit (stock diminué, ligne `vente` insérée) ;
2. `vendre` échoue pour le deuxième produit et lève l'exception vérifiée ;
3. l'exception remonte au client **sans marquer la transaction comme annulée** ;
4. la transaction est **validée** (commit) avec le premier produit seulement.

On obtient donc une **commande partielle** : le premier produit est vendu et le stock diminué, alors que la commande est refusée. Le test 8 (« aucun stock modifié ») échouerait. Pour corriger, il faut soit étendre `RuntimeException`, soit annoter l'exception avec `@ApplicationException(rollback = true)`, comme c'est le cas ici.

## Question 4 : Pourquoi ne pas injecter `PanierService` avec `@EJB` dans un champ de `PanierServlet` ? Vérifiez-le avec deux navigateurs différents.

**Raison :** une servlet est un **singleton partagé par tous les utilisateurs**, et ses champs sont initialisés **une seule fois**. Un `@EJB private PanierService panier` dans la servlet donnerait donc **un seul panier `@Stateful` pour tout le monde**. Or un bean `@Stateful` est fait pour être associé à **un seul client** : chaque référence obtenue correspond à une instance dédiée.

Conséquences d'une injection dans un champ :
- tous les utilisateurs partagent le même panier, avec des ajouts mélangés et un total commun ;
- des requêtes simultanées accèdent à la même instance, ce que le conteneur n'autorise pas en parallèle sur un bean stateful (risque de `ConcurrentAccessException`) ;
- après une commande réussie, la méthode `@Remove` détruit l'instance. Tous les utilisateurs se retrouveraient alors avec une référence invalide (`NoSuchEJBException`).

**La solution du TP :** faire une recherche JNDI (`java:module/PanierService`) **une seule fois par utilisateur**, puis ranger la référence dans la **session HTTP**. Chaque session obtient sa propre instance, et après une commande réussie on la retire de la session.

**Vérification avec deux navigateurs :** avec l'injection dans un champ, un produit ajouté dans Chrome apparaît dans le panier de Firefox. Avec la version JNDI + session, chaque navigateur (donc chaque session) a son propre panier : c'est le test 9, « deux paniers indépendants ».
