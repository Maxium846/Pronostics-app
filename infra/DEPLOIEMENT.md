# Mise en production — maligueprono.fr

Guide de la première mise en ligne sur un VPS (Hostinger, Ubuntu, modèle Docker).
Les commandes précédées de `PC>` se tapent sur ton PC Windows (PowerShell), celles précédées de `serveur$` sur le serveur, une fois connecté en SSH.

> Ne colle jamais un mot de passe, une clé privée ou le contenu du fichier `.env` dans une conversation, un ticket ou un commit.

---

## 0. Ce qu'il faut avant de commencer

- Le domaine `maligueprono.fr` acheté.
- Un VPS commandé : Ubuntu (24.04 LTS), modèle **Docker**, centre de données en Europe.
- L'adresse IP du serveur (affichée dans le panneau Hostinger), notée `IP_DU_SERVEUR` ci-dessous.

## 1. Se connecter avec une clé SSH (pas de mot de passe)

Une clé SSH est une paire de fichiers : la clé **privée** reste sur ton PC, la clé **publique** va sur le serveur. Impossible à deviner, contrairement à un mot de passe.

```
PC> ssh-keygen -t ed25519 -C "maxime-pc"
```
Accepte l'emplacement proposé et choisis une phrase de passe. Puis affiche la clé **publique** :
```
PC> Get-Content $env:USERPROFILE\.ssh\id_ed25519.pub
```
Copie cette ligne dans le panneau Hostinger (VPS > Paramètres > Clés SSH), puis connecte-toi :
```
PC> ssh root@IP_DU_SERVEUR
```

## 2. Sécuriser le serveur

Mettre à jour le système et activer les mises à jour de sécurité automatiques :
```
serveur$ apt update && apt upgrade -y
serveur$ apt install -y unattended-upgrades
serveur$ dpkg-reconfigure -plow unattended-upgrades
```

Créer un utilisateur dédié (on évite de tout faire en `root`) et lui donner ta clé :
```
serveur$ adduser deploy
serveur$ usermod -aG sudo,docker deploy
serveur$ mkdir -p /home/deploy/.ssh
serveur$ cp /root/.ssh/authorized_keys /home/deploy/.ssh/
serveur$ chown -R deploy:deploy /home/deploy/.ssh && chmod 700 /home/deploy/.ssh && chmod 600 /home/deploy/.ssh/authorized_keys
```

**Dans un deuxième terminal**, vérifie que `ssh deploy@IP_DU_SERVEUR` fonctionne. Seulement ensuite, interdis les mots de passe et la connexion directe en root :
```
serveur$ printf "PasswordAuthentication no\nPermitRootLogin no\n" > /etc/ssh/sshd_config.d/99-durcissement.conf
serveur$ systemctl restart ssh
```

Pare-feu : n'ouvrir que SSH, HTTP et HTTPS :
```
serveur$ ufw allow OpenSSH
serveur$ ufw allow 80/tcp
serveur$ ufw allow 443/tcp
serveur$ ufw allow 443/udp
serveur$ ufw enable
```
Si Hostinger propose aussi un pare-feu dans son panneau, applique les mêmes règles (22, 80, 443).

> Attention : Docker contourne `ufw` pour les ports qu'un conteneur publie. C'est pourquoi `docker-compose.prod.yml` ne publie **que** les ports de Caddy : la base et le backend n'ont pas de section `ports`.

À partir d'ici, connecte-toi toujours avec `ssh deploy@IP_DU_SERVEUR`.

## 3. Relier le domaine au serveur (DNS)

Dans la zone DNS de `maligueprono.fr` (chez le registraire) :

| Type | Nom | Valeur |
|---|---|---|
| A | `@` | `IP_DU_SERVEUR` |
| A | `www` | `IP_DU_SERVEUR` |

Supprime les éventuels enregistrements A ou AAAA par défaut qui pointent ailleurs (page de parking).
Si le serveur a une adresse IPv6, ajoute aussi deux enregistrements `AAAA` ; sinon n'en mets aucun.

La propagation prend de quelques minutes à quelques heures. Pour vérifier :
```
PC> nslookup maligueprono.fr
```
La réponse doit afficher `IP_DU_SERVEUR`. **Attends que ce soit le cas avant l'étape 6** : Caddy a besoin que le domaine pointe vers le serveur pour obtenir le certificat HTTPS.

## 4. Récupérer le code (dépôt privé)

Le serveur a besoin de lire ton dépôt GitHub privé. On lui donne une **clé de déploiement** : elle n'ouvre que ce dépôt, en lecture seule.

```
serveur$ ssh-keygen -t ed25519 -C "deploy-maligueprono" -f ~/.ssh/github_deploy -N ""
serveur$ cat ~/.ssh/github_deploy.pub
```
Sur GitHub : ton dépôt > Settings > Deploy keys > Add deploy key, colle la clé, **ne coche pas** « Allow write access ».

```
serveur$ printf "Host github.com\n  IdentityFile ~/.ssh/github_deploy\n" >> ~/.ssh/config
serveur$ git clone git@github.com:TON_COMPTE/TON_DEPOT.git maligueprono
```

## 5. Créer les secrets de production

```
serveur$ cd ~/maligueprono/infra
serveur$ cp .env.prod.example .env
serveur$ openssl rand -base64 32     # copie le résultat pour DB_PASSWORD
serveur$ openssl rand -base64 48     # copie le résultat pour JWT_SECRET
serveur$ nano .env                   # remplace les deux valeurs, enregistre (Ctrl+O, Entrée, Ctrl+X)
serveur$ chmod 600 .env              # lisible par toi seul
```
Garde une copie de ces secrets dans un gestionnaire de mots de passe : sans `DB_PASSWORD`, plus d'accès à la base.

## 6. Premier lancement

```
serveur$ docker compose -f docker-compose.prod.yml up -d --build
```
La première construction prend plusieurs minutes (Maven télécharge les dépendances). Suivre ce qui se passe :
```
serveur$ docker compose -f docker-compose.prod.yml ps
serveur$ docker compose -f docker-compose.prod.yml logs -f backend
serveur$ docker compose -f docker-compose.prod.yml logs -f caddy
```
Dans les logs du backend, tu dois voir Flyway appliquer V1 et V2, puis `Started BackendApplication`. Dans ceux de Caddy, l'obtention du certificat (`certificate obtained successfully`).

## 7. Vérifier

- `https://maligueprono.fr` affiche la page de connexion, avec le cadenas.
- `http://maligueprono.fr` et `https://www.maligueprono.fr` redirigent vers `https://maligueprono.fr`.
- Inscription, connexion, page d'accueil, déconnexion : tout fonctionne.
- 6 mauvais mots de passe d'affilée : le 6e affiche « Trop de tentatives ».
- Rien d'autre n'est ouvert :
  ```
  serveur$ sudo ss -tlnp
  ```
  Seuls 22 (SSH), 80 et 443 doivent écouter sur l'extérieur. **Pas de 5432, 8080 ni 8081.**

## 8. Mettre à jour le site

Après chaque `git push` sur `main` (une fois la CI verte) :
```
serveur$ cd ~/maligueprono && git pull
serveur$ cd infra && docker compose -f docker-compose.prod.yml up -d --build
```
Les données ne sont pas perdues : elles sont dans le volume `postgres_data`. Cette étape sera automatisée par GitHub Actions (déploiement continu).

## 9. Sauvegarder la base

Sauvegarde manuelle :
```
serveur$ cd ~/maligueprono/infra
serveur$ docker compose -f docker-compose.prod.yml exec -T postgres pg_dump -U pronoleague pronoleague | gzip > ~/sauvegarde-$(date +%F).sql.gz
```
Rapatrier la sauvegarde sur ton PC :
```
PC> scp deploy@IP_DU_SERVEUR:~/sauvegarde-*.sql.gz .
```
Une sauvegarde qui reste uniquement sur le serveur ne protège pas si le serveur disparaît. On automatisera une sauvegarde quotidienne, copiée hors du serveur.

## Commandes de secours

| Besoin | Commande (dans `infra`) |
|---|---|
| Voir l'état des conteneurs | `docker compose -f docker-compose.prod.yml ps` |
| Voir les logs | `docker compose -f docker-compose.prod.yml logs -f backend` |
| Redémarrer un service | `docker compose -f docker-compose.prod.yml restart backend` |
| Tout arrêter (données conservées) | `docker compose -f docker-compose.prod.yml down` |
| **Ne jamais faire en prod** | `docker compose ... down -v` : supprime la base et les certificats |
