/* ==========================================================================
   progression.js — suivi de lecture et export / import de l'état global
   Ne suppose JAMAIS localStorage disponible.
   ========================================================================== */

(function () {
  'use strict';

  const $  = (s, r) => (r || document).querySelector(s);
  const $$ = (s, r) => Array.prototype.slice.call((r || document).querySelectorAll(s));

  const CLE = 'eaj_progression_v1';
  const CLE_HISTORIQUE = 'eaj_quiz_historique_v1';

  const DISPO = (function () {
    try {
      const k = '__eaj_p__';
      window.localStorage.setItem(k, '1');
      window.localStorage.removeItem(k);
      return true;
    } catch (e) { return false; }
  })();

  function lire() {
    if (!DISPO) return { pages: {} };
    try {
      const v = JSON.parse(window.localStorage.getItem(CLE) || 'null');
      return (v && typeof v === 'object' && v.pages) ? v : { pages: {} };
    } catch (e) { return { pages: {} }; }
  }

  function ecrire(obj) {
    if (!DISPO) return false;
    try { window.localStorage.setItem(CLE, JSON.stringify(obj)); return true; }
    catch (e) { return false; }
  }

  /* ------------------------------------------------------------------ */
  /* Marquer la page courante comme lue                                  */
  /* ------------------------------------------------------------------ */
  function marquerLue() {
    const id = document.body.dataset.page;
    if (!id || !DISPO) return;
    const p = lire();
    // On enregistre la première visite ; les visites suivantes ne changent rien
    if (!p.pages[id]) {
      p.pages[id] = { vuLe: new Date().toISOString(), visites: 1 };
    } else {
      p.pages[id].visites = (p.pages[id].visites || 1) + 1;
      p.pages[id].derniereVisite = new Date().toISOString();
    }
    ecrire(p);
  }

  /* ------------------------------------------------------------------ */
  /* Afficher l'état de progression sur la page d'accueil                */
  /* ------------------------------------------------------------------ */
  function peindreEtatIndex() {
    const cibles = $$('[data-page-id]');
    if (!cibles.length) return;
    const p = lire();

    cibles.forEach(function (el) {
      const id = el.dataset.pageId;
      const info = p.pages[id];
      const temoin = $('.temoin', el);
      if (info && temoin) {
        temoin.textContent = '●';
        temoin.style.color = 'var(--vert)';
        temoin.title = 'Page consultée le ' + new Date(info.vuLe).toLocaleDateString('fr-FR');
      } else if (temoin) {
        temoin.textContent = '○';
        temoin.style.color = 'var(--gris-300)';
        temoin.title = 'Page non encore consultée';
      }
    });

    // Compteur global
    const compteur = $('#compteur-pages');
    if (compteur) {
      const total = cibles.length;
      const vues = cibles.filter(function (c) { return p.pages[c.dataset.pageId]; }).length;
      compteur.textContent = vues + ' / ' + total + ' pages consultées';
    }
  }

  /* ------------------------------------------------------------------ */
  /* Export / import de la progression complète (hors quiz)              */
  /* ------------------------------------------------------------------ */
  function exporterTout() {
    let historique = [];
    if (DISPO) {
      try { historique = JSON.parse(window.localStorage.getItem(CLE_HISTORIQUE) || '[]'); } catch (e) { historique = []; }
    }
    const donnees = {
      application: 'ESPACE-APPRENTISSAGE-JAVA',
      version: 1,
      exporteLe: new Date().toISOString(),
      progression: lire(),
      historiqueQuiz: Array.isArray(historique) ? historique : []
    };
    const json = JSON.stringify(donnees, null, 2);
    const nom = 'progression-java-' + new Date().toISOString().slice(0, 10) + '.json';

    try {
      const blob = new Blob([json], { type: 'application/json' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url; a.download = nom;
      document.body.appendChild(a); a.click(); document.body.removeChild(a);
      setTimeout(function () { URL.revokeObjectURL(url); }, 800);
      message('Export généré : ' + nom);
    } catch (e) {
      const zone = $('#zone-export');
      if (zone) {
        zone.hidden = false;
        const ta = $('#texte-export', zone) || zone.appendChild(document.createElement('textarea'));
        ta.value = json;
        ta.style.width = '100%';
        ta.rows = 10;
        ta.select();
        message('Téléchargement indisponible : copiez le texte ci-dessous.');
      }
    }
  }

  function importerTout(fichier) {
    if (!fichier) return;
    const fr = new FileReader();
    fr.onload = function () {
      let d;
      try { d = JSON.parse(fr.result); }
      catch (e) { alert('Fichier illisible : JSON invalide.'); return; }

      if (!d || (!d.progression && !d.historiqueQuiz)) {
        alert('Ce fichier ne contient ni progression ni historique.');
        return;
      }

      const actuels = lire();
      const nbActuels = Object.keys(actuels.pages || {}).length;
      const nbNouveaux = d.progression && d.progression.pages ? Object.keys(d.progression.pages).length : 0;

      const question = nbActuels
        ? 'Vous avez ' + nbActuels + ' page(s) dans votre progression actuelle.\n\n' +
          'L\'import de ' + nbNouveaux + ' page(s) et de ' +
          (Array.isArray(d.historiqueQuiz) ? d.historiqueQuiz.length : 0) + ' tentative(s) de quiz\n' +
          'VA REMPLACER votre progression actuelle.\n\nContinuer ?\n\n' +
          '(Annuler ne modifie rien.)'
        : 'Importer ' + nbNouveaux + ' page(s) et ' +
          (Array.isArray(d.historiqueQuiz) ? d.historiqueQuiz.length : 0) + ' tentative(s) ?';

      if (!confirm(question)) return;

      if (!DISPO) {
        alert('Import impossible : le stockage du navigateur est indisponible.');
        return;
      }

      try {
        if (d.progression && d.progression.pages) {
          window.localStorage.setItem(CLE, JSON.stringify({ pages: d.progression.pages }));
        }
        if (Array.isArray(d.historiqueQuiz)) {
          window.localStorage.setItem(CLE_HISTORIQUE, JSON.stringify(d.historiqueQuiz));
        }
        message('✓ Import terminé.');
        peindreEtatIndex();
      } catch (e) {
        alert('Import échoué : ' + (e && e.name === 'QuotaExceededError'
          ? 'le stockage est plein.' : 'erreur d\'écriture dans le stockage.'));
      }
    };
    fr.onerror = function () { alert('Impossible de lire le fichier.'); };
    fr.readAsText(fichier);
  }

  function effacerTout() {
    if (!DISPO) { alert('Stockage indisponible sur ce navigateur.'); return; }
    if (!confirm('Effacer TOUTE la progression et TOUT l\'historique de quiz enregistrés sur cet appareil ?\n\n' +
                 'Cette action est irréversible. Exportez d\'abord si vous voulez conserver vos données.')) return;
    try {
      window.localStorage.removeItem(CLE);
      window.localStorage.removeItem(CLE_HISTORIQUE);
      message('Progression effacée.');
      peindreEtatIndex();
    } catch (e) { alert('Effacement impossible.'); }
  }

  function message(txt) {
    const z = $('#avis-progression');
    if (!z) return;
    z.hidden = false;
    z.textContent = txt;
    setTimeout(function () { z.hidden = true; }, 5000);
  }

  /* ------------------------------------------------------------------ */
  function init() {
    if (!DISPO) {
      const avis = $('[data-avert-stockage]');
      if (avis) avis.hidden = false;
    } else {
      marquerLue();
    }

    peindreEtatIndex();

    const b1 = $('#btn-export-tout');
    if (b1) b1.addEventListener('click', exporterTout);

    const b2 = $('#champ-import-tout');
    if (b2) {
      b2.addEventListener('change', function () {
        importerTout(b2.files[0]);
        b2.value = '';
      });
    }

    const b3 = $('#btn-effacer-tout');
    if (b3) b3.addEventListener('click', effacerTout);
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
  } else {
    init();
  }
})();
