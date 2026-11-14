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