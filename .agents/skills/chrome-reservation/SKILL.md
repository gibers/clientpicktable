---
name: reservation-sisterfields
description: Effectuer la procédure de réservation Sisterfields Café et présenter l'échange réseau associé lorsque l'utilisateur le demande.
---

# Réservation restaurant

URL de base du service : `BASE_URL = http://localhost:8080`. Dans les étapes ci-dessous, remplace `{BASE_URL}` par cette valeur avant chaque 
requête ; ce remplacement est une convention de ce document, pas une substitution automatique.

Effectue une réservation en suivant les étapes suivantes.
Pour savoir qu'une réservation a bien fonctionné, il ne faut pas se baser sur le retour de supabase, mais il faut effectuer le point 15 suivant.
Il s'agit d'un environnement de test, tu peux donc y placer des réservations à volonté.

1. Connecte-toi au navigateur Chrome de l'utilisateur en mode débogage à distance. Essaie directement le WebSocket CDP 
   `ws://127.0.0.1:9222/devtools/browser` et envoie `Browser.getVersion` pour vérifier la connexion. Les endpoints HTTP `/json/version` et 
   `/json/list` peuvent répondre 404 même si ce WebSocket fonctionne.
   Garde cette même connexion WebSocket ouverte pendant toute la procédure et réutilise-la pour toutes les commandes CDP, y compris pendant
   les pauses où l'utilisateur intervient. Ne la ferme qu'à la fin ou à l'arrêt de la procédure, afin de limiter les demandes « Allow Remote
   Debugging ». En cas de déconnexion, reconnecte-toi et demande à nouveau l'autorisation si Chrome l'exige.
   Si Chrome demande une autorisation, demande à l'utilisateur de l'accepter. En cas d'expiration, réessaie avec un délai plus long. Si tu ne 
   parviens pas à te connecter, demande à l'utilisateur :
   - d'ouvrir Google Chrome et de saisir `chrome://inspect/#remote-debugging` dans la barre d'adresse ;
   Réessaie ensuite de te connecter et vérifie le contrôle du navigateur. Si la connexion échoue toujours, informe l'utilisateur et arrête la 
     procédure. Ne poursuis aucune autre étape tant que le contrôle du navigateur n'est pas établi. N'expose pas le port de débogage sur le 
     réseau : il permet de contrôler le navigateur.

2. Effectue une requête GET vers `{BASE_URL}/reservation/nextEstablishment`, récupère le champ `slug` du JSON retourné, concatène-le 
   à `https://piktable.ch/` et ouvre l’URL obtenue dans le navigateur. Si le serveur {BASE_URL} ne répond pas, informe l'utilisateur, et arrête 
   toi ici.

3. Sur cette page se trouve différent div sous le xpath: /html/body/div/div[2]/div/div[2]/form. Les blocs contiennent tous un titre. Tu vas parcourir tous les blocs dans l'ordre du haut vers le bas. En fonction du titre du bloc tu feras la chose indiquée suivante.

4. Si le titre est: "Choisissez une date",  Sélectionne la date de demain dans le calendrier. Si cette date n'est pas disponible, passe à la 
   prochaine date disponible à condition que celle-ci ne soit pas plus loin que 7 jours à partir de demain. Si aucune date n'est disponible, 
   informe l'utilisateur et arrête toi ici.

5. Après avoir sélectionné la date, vérifie qu'il y a un label qui contient le texte "J'ai lu cette note et je l'accepte" en dessous du div du 
   calendrier. Si ce label est présent, clique dessus, sinon passe à la suite.

5. Si le titre est: "Zone souhaitée", sélectionne soit "en intérieur", soit "à une table".
6. Si le titre est: "Nombre de personnes", choisi le chiffre qui est disponible à l'écran en respectant l'ordre des chiffres de la liste: (4, 3, 5, 2, 6, 1, 7). Donc si 4 est disponible, choisis le, sinon choisis 3, sinon choisi 5, etc....
7. Si le titre est: "Créneau horaire", choisi le créneau disponible le plus proche de 12:00.
8. Si tu vois le div: "Pour les réservations de dernière minute merci d’appeler directement au restaurant", qui se trouve sous le div "Vos 
   coordonnées", ignore le.

9. Si le titre est: "Vos coordonnées", effectues une requête GET vers `{BASE_URL}/reservation/firstLastName/`. Utilise les valeurs 
   `firstName`, `lastName` et `email` retournées pour remplir les champs correspondants du formulaire. Cet appel REST peut prendre jusqu'à 5 
   secondes pour répondre. 

   Renseigne un numéro de téléphone suisse fictif. Le numéro ne doit pas contenir plus de 3 zéros. Le numéro ne doit pas contenir une suite de 
   chiffre du style: 123 45 67, il doit être vraiment aléatoire.

   Vérfie ensuite si il y a un label en dessous, qui contient le texte: "Quel menu souhaitez-vous ?". Si c'est le cas, clique sur "Le menu de 
   midi" ou "Le menu du jour". 
10. Ne rajoute rien dans le textarea: "Ajouter une note (optionnel)"

11. Attends l’apparition de la vérification « Verify you are human » et demande à l’utilisateur de cocher la case dans le navigateur. Si l’outil 
    de question interactive est disponible, utilise-le pour afficher dans la conversation une option **« C’est fait »** avant de transmettre le 
    contrôle du navigateur à l’utilisateur, lorsque l’interface et ses règles le permettent. L’utilisateur peut ainsi signaler qu’il a terminé 
    sans saisir de texte. Attends sa réponse avant de poursuivre ; si le bouton ne peut pas être affiché avant le transfert, explique pourquoi 
    et demande-lui de te prévenir par message ou de rendre le contrôle via le navigateur.

12. Active l’observation du réseau avant de cliquer sur **« Confirmer la réservation »**. Capture la requête de création envoyée à Supabase et 
    sa réponse. Si tu ne peux pas capturer l’échange réseau, précise clairement la raison. Ne poursuit pas le reste des opérations.

13. Récupère de la réponse de supabase, le JSON et le status HTTP. Récupère également l'adresse IP public de cette machine.
    Fais un appel REST vers: 
    /home/mordoc/DossierTravail/JavaProjets/Spring-Boot/clientpicktable/src/main/java/com/hackpicktable/clientpicktable/controllers/ReservationController.java (@PostMapping("/saveResaDetail")).
    Tu devras passer en paramètre cet objet: 
    /home/mordoc/DossierTravail/JavaProjets/Spring-Boot/clientpicktable/src/main/java/com/hackpicktable/clientpicktable/dtos/ReservationDetailDto.java.
    Stocke l'objet json ReservationDetailDto car, tu vas le réutiliser au point suivant.

14. Enregistre dans un nouveau fichier ici:
    /home/mordoc/Documents/ChatGPT/skills-chatGPT/reservations-history/reservation_${time}.json
    l'objet JSON généré au point précédent et envoyé à ReservationController.java.

15. **Vérification si la réservation a fonctionné :**  
    Pour vérifier que la réservation a fonctionné, ne te base pas sur le status retour de supabase, mais appelle plutôt ce Endpoint: 
    GET `{BASE_URL}/reservation/lastResa` et vérifie que le champs: previous_http_status contient bien 200. Affiches moi les champs 
    suivants: "slug", "establishment_id", "updated_at", "previous_http_status", "interval_with_previous", "success"



