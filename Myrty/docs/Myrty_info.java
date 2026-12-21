/*
I. Explication projet
Je trouve que Myrty c'est un joli nom pour le projet.

Le projet est sous forme MVC (code) + création des niveaux.

Il y a 2 package en plus persistence et service.
persistence : lire et écrire les données
service : les règles de gestion de l'application

Contrôleur  ->  Service  ->  Dépôt (interface)  ->  fichier
 (réagit        (règles)     (stockage)
  aux clics)


II. Blabla utile
Il manque : certaines annotations dans view même si j'ai pu en mettre certains à jour.
Je l'ai testé sur mon PC en mettant des niveaux de merde mais il faut en faire des vrais.

III. Compilation 
mvn compile exec:java
Le code est compilable avec Maven mais du coup il y a plein de lignes rouges (Normalement ce sont juste les différences en Maven et juste compiler avec le main).

Test : 
  cd Myrty
  mvn test

 Nettoyage :
 mvn clean compile exec:java
*/
