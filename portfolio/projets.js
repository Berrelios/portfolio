const projets = [
  {
    titre: "Direction d'école",
    resume: "Application web pour un directeur d'école primaire : effectifs, fiches élèves et classes du CP au CM2.",
    technologies: ["Java 17", "Spring Boot", "Angular"],
    categorie: "Application web",
    url: "http://127.0.0.1:4200",
    disponible: true
  },
  {
    titre: "Guichet bancaire",
    resume: "Application de guichet : comptes courants, épargne, épargne logement, Livret A et comptes à terme, avec dépôts, retraits et virements.",
    technologies: ["Java 17", "Spring Boot", "Angular"],
    categorie: "Application web",
    url: "http://127.0.0.1:4201",
    disponible: true
  }
];

const liste = document.querySelector("#liste");

for (const projet of projets) {
  const article = document.createElement("article");
  article.className = "carte";
  const techniques = projet.technologies.map((nom) => `<li>${nom}</li>`).join("");
  const lien = projet.disponible
    ? `<a class="ouvrir" href="${projet.url}">Ouvrir le projet</a>`
    : `<span class="attente">Bientôt en ligne</span>`;

  article.innerHTML = `
    <p class="categorie">${projet.categorie}</p>
    <h2>${projet.titre}</h2>
    <p>${projet.resume}</p>
    <ul>${techniques}</ul>
    ${lien}
  `;
  liste.append(article);
}
