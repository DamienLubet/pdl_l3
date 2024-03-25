# Projet Développement logiciel - Groupe L3D

### Informations techniques
Ce projet a été testé sur Debian. Le client a été testé sur Firefox, et également sur Chrome.

Pour lancer le projet, il y a besoin d'une base de données du CREMI, ayant le plugin pgvector. Il faut avant de lancer le projet faire les commandes
export DATABASE_NAME=name
export DATABASE_PASSWORD=password,
en remplaçant name et password par les identifiants de votre base de données.
/!\ Attention, le lancement du projet va réinitialiser la table 'images' de votre base de données.

Générez l'intégralité du projet avec la commande :
mvn clean install

Lancez le serveur avec:
mvn --projects backend spring-boot:run  


### Besoins implémentés
Tous les besoins du noyau commun ont été implémentés, voici les spécifications:
- Images avec le même nom: le projet supporte d'avoir plusieurs images avec le même nom sur le serveur. C'est fait en ajoutant le timestamp en préfixe du nom de l'image, pour pouvoir différencier plusieurs images ayant le même nom. On aura donc, sur le serveur, dans le dossier resources/images, des images avec un nom de la forme '12345678#image.png'.
- Les histogrammes 3D RGB sont calculés en utilisant des "tranches de valeurs" de 25, par exemple, pour une valeur allant de 0 à 25, on comptera cela comme la valeur 0, pour une valeur allant de 26 à 50, on comptera la valeur 1, etc... Cela permet de représenter l'histogramme avec un tableau de taille 25^3 au lieu de 255^3
- Le même procédé est utilisé pour les valeurs de teinte, avec des tranches de 3 valeurs, on a donc 120 valeurs de teinte possible au lieu de 360.
- Une requête supplémentaire /images/{id}/metadata a été ajoutée, pour permettre de récupérer les metadonnées d'une image ayant un id donné (cela nous était utile pour le client).
