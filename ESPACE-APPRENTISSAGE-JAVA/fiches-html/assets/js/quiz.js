/* ==========================================================================
   quiz.js — moteur d'évaluation
   11 types de questions · 4 niveaux · 2 modes · note sur 20 · historique
   Aucune dépendance externe. localStorage traité comme NON FIABLE.
   ========================================================================== */

(function () {
  'use strict';

  /* ====================================================================== */
  /* 0. Utilitaires                                                          */
  /* ====================================================================== */
  const $  = (s, r) => (r || document).querySelector(s);
  const $$ = (s, r) => Array.prototype.slice.call((r || document).querySelectorAll(s));

  function esc(s) {
    return String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
  }
  function normaliser(s) {
    return String(s)
      .toLowerCase()
      .normalize('NFD').replace(/[\u0300-\u036f]/g, '')   // sans accents
      .replace(/[^a-z0-9]+/g, ' ')
      .trim();
  }
  function melanger(t) {
    const a = t.slice();
    for (let i = a.length - 1; i > 0; i--) {
      const j = Math.floor(Math.random() * (i + 1));
      const tmp = a[i]; a[i] = a[j]; a[j] = tmp;
    }
    return a;
  }

  /* Stockage protégé ------------------------------------------------------ */
  const STOCKAGE_DISPO = (function () {
    try {
      const k = '__eaj_test__';
      window.localStorage.setItem(k, '1');
      window.localStorage.removeItem(k);
      return true;
    } catch (e) { return false; }
  })();

  const CLE_HISTORIQUE = 'eaj_quiz_historique_v1';

  function lireHistorique() {
    if (!STOCKAGE_DISPO) return [];
    try {
      const brut = window.localStorage.getItem(CLE_HISTORIQUE);
      if (!brut) return [];
      const v = JSON.parse(brut);
      return Array.isArray(v) ? v : [];
    } catch (e) { return []; }
  }
  function ecrireHistorique(arr) {
    if (!STOCKAGE_DISPO) return { ok: false, raison: 'stockage-indisponible' };
    try {
      window.localStorage.setItem(CLE_HISTORIQUE, JSON.stringify(arr));
      return { ok: true };
    } catch (e) {
      return { ok: false, raison: e && e.name === 'QuotaExceededError' ? 'quota' : 'inconnue' };
    }
  }

  /* ====================================================================== */
  /* 1. État global du quiz                                                  */
  /* ====================================================================== */
  const etat = {
    banque: [],
    mode: 'entrainement',        // 'entrainement' | 'evaluation'
    niveauFiltre: 0,             // 0 = tous
    questions: [],               // questions tirées
    reponses: {},                // id -> réponse de l'utilisateur
    validees: {},                // id -> bool (correction déjà révélée)
    terminee: false,
    debut: null,
    ordresAffiches: {},          // ordre initial des questions « remise en ordre »
    ecouteursInstalles: false
  };

  /* ====================================================================== */
  /* 2. Rendu d'une question selon son type                                  */
  /* ====================================================================== */

  /* --- 2.1 Énoncé + éventuel bloc de code --- */
  function rendreEnonce(q) {
    // Un énoncé de texte à trous peut porter les trous lui-même : dans ce cas
    // le corps interactif l'affiche déjà rempli, on ne le réaffiche pas avec
    // ses marqueurs {{n}} bruts.
    let texte = q.enonce;
    if (q.type === 'texte-a-trous' && q.texte === undefined) {
      texte = 'Complétez le texte ci-dessous.';
    }
    let html = '<div class="enonce">' + texte + '</div>';
    // Le programme à compléter est rendu interactif dans le corps : inutile de
    // l'afficher une seconde fois, en version statique et criblée de marqueurs.
    if (q.code && q.type !== 'completer-programme') {
      html += '<div class="bloc-code avec-num" style="margin:.6rem 0">' +
              '<div class="entete-code"><span class="nom-fichier">' + esc(q.codeFichier || 'Extrait de code') + '</span></div>' +
              '<pre><code>' + esc(q.code).split('\n').map(function (l) {
                return '<span class="ln">' + (l === '' ? '&nbsp;' : esc(l)) + '</span>';
              }).join('') + '</code></pre></div>';
    }
    return html;
  }

  /* --- 2.2 Rendu du corps interactif selon le type --- */
  function rendreCorps(q) {
    const id = q.id;
    const rep = etat.reponses[id];

    switch (q.type) {

      /* ---------- TYPE 1 : QCM à réponse unique ---------- */
      case 'qcm':
        return '<ul class="choix" role="radiogroup">' +
          q.choix.map(function (c, i) {
            const sel = rep === i;
            return '<li><label><input type="radio" name="q_' + id + '" value="' + i + '"' +
                   (sel ? ' checked' : '') + ' data-q="' + id + '">' +
                   '<span>' + c.texte + '</span></label></li>';
          }).join('') + '</ul>';

      /* ---------- TYPE 2 : QCM à réponses multiples ---------- */
      case 'qcm-multiple':
        return '<ul class="choix">' +
          q.choix.map(function (c, i) {
            const sel = Array.isArray(rep) && rep.indexOf(i) !== -1;
            return '<li><label><input type="checkbox" name="q_' + id + '_' + i + '" value="' + i + '"' +
                   (sel ? ' checked' : '') + ' data-qmulti="' + id + '">' +
                   '<span>' + c.texte + '</span></label></li>';
          }).join('') + '</ul>';

      /* ---------- TYPE 3 : VRAI / FAUX ---------- */
      case 'vrai-faux':
        return '<ul class="choix">' +
          [['Vrai', true], ['Faux', false]].map(function (p) {
            const sel = rep === p[1];
            return '<li><label><input type="radio" name="q_' + id + '" value="' + p[1] + '"' +
                   (sel ? ' checked' : '') + ' data-q="' + id + '">' +
                   '<span>' + p[0] + '</span></label></li>';
          }).join('') + '</ul>';

      /* ---------- TYPE 4 : APPARIEMENT ---------- */
      case 'appariement': {
        const droite = melanger(q.paires.map(function (p, i) { return { i: i, texte: p.droite }; }));
        let h = '<p class="texte-petit">Associez chaque élément de gauche à sa correspondance.</p><div class="appariement">';
        q.paires.forEach(function (p, i) {
          const choixActuel = rep && rep[i] !== undefined ? rep[i] : '';
          h += '<div class="ligne-appariement" style="display:flex;gap:.5rem;align-items:flex-start;margin-bottom:.5rem;flex-wrap:wrap">' +
               '<div style="flex:1 1 45%;min-width:9rem;font-size:.9rem;padding-top:.55rem">' + p.gauche + '</div>' +
               '<select data-appariement="' + id + '" data-gauche="' + i + '" ' +
               'style="flex:1 1 45%;min-width:9rem;padding:.6rem;border:2px solid var(--gris-200);border-radius:6px;font-size:.88rem;min-height:2.7rem">' +
               '<option value="">— choisir —</option>' +
               droite.map(function (d) {
                 return '<option value="' + d.i + '"' + (String(choixActuel) === String(d.i) ? ' selected' : '') + '>' + d.texte + '</option>';
               }).join('') +
               '</select></div>';
        });
        return h + '</div>';
      }

      /* ---------- TYPE 5 : TEXTE À TROUS ---------- */
      case 'texte-a-trous': {
        // Le support du texte à trous peut être `texte` (corps séparé)
        // ou `enonce` (une seule consigne porteuse des trous).
        let texte = (q.texte !== undefined) ? q.texte : q.enonce;
        q.trous.forEach(function (t, i) {
          const val = rep && rep[i] !== undefined ? esc(rep[i]) : '';
          texte = texte.replace('{{' + i + '}}',
            '<input type="text" class="trou" data-trou="' + id + '" data-index="' + i + '" value="' + val + '" ' +
            'placeholder="…" autocomplete="off" spellcheck="false" ' +
            'style="width:' + Math.max(6, (t.reponse || '').length + 1.5) + 'ch;font-family:var(--mono);font-size:.88rem;' +
            'padding:.4rem .5rem;border:2px solid var(--bleu-200);border-radius:5px;background:var(--bleu-050)">');
        });
        return '<div style="font-size:.93rem;line-height:2.1">' + texte + '</div>';
      }

      /* ---------- TYPE 6 : REMISE EN ORDRE ---------- */
      case 'ordre': {
        // L'ordre affiché doit être STABLE d'un rendu à l'autre : on le mémorise
        if (!etat.ordresAffiches[id]) {
          etat.ordresAffiches[id] = melanger(q.elements.map(function (_, i) { return i; }));
        }
        const ordreAffiche = rep && rep.ordre ? rep.ordre : etat.ordresAffiches[id];
        let h = '<p class="texte-petit">Remettez ces éléments dans le bon ordre. Utilisez les flèches.</p><ul class="liste-ordre" style="list-style:none;padding:0">';
        ordreAffiche.forEach(function (idx, pos) {
          h += '<li style="display:flex;align-items:center;gap:.5rem;background:var(--blanc);border:1px solid var(--gris-200);' +
               'border-radius:6px;padding:.5rem .6rem;margin-bottom:.4rem;font-size:.88rem">' +
               '<span style="flex:0 0 1.5rem;font-family:var(--mono);font-weight:700;color:var(--bleu-500)">' + (pos + 1) + '.</span>' +
               '<span style="flex:1">' + q.elements[idx] + '</span>' +
               '<button type="button" class="btn-deplacer" data-ordre="' + id + '" data-pos="' + pos + '" data-dir="-1" ' +
               'style="border:1px solid var(--gris-300);background:var(--blanc);border-radius:4px;width:2.2rem;height:2.2rem;cursor:pointer"' +
               (pos === 0 ? ' disabled' : '') + ' aria-label="Monter">▲</button>' +
               '<button type="button" class="btn-deplacer" data-ordre="' + id + '" data-pos="' + pos + '" data-dir="1" ' +
               'style="border:1px solid var(--gris-300);background:var(--blanc);border-radius:4px;width:2.2rem;height:2.2rem;cursor:pointer"' +
               (pos === ordreAffiche.length - 1 ? ' disabled' : '') + ' aria-label="Descendre">▼</button></li>';
        });
        return h + '</ul>';
      }

      /* ---------- TYPE 7 : LECTURE DE CODE (choix) ---------- */
      case 'lecture-code':
        return rendreCorps({ ...q, type: 'qcm' });

      /* ---------- TYPE 8 : DÉTECTION D'ERREUR (choix) ---------- */
      case 'detection-erreur':
        return rendreCorps({ ...q, type: 'qcm' });

      /* ---------- TYPE 9 : RÉPONSE COURTE ---------- */
      case 'reponse-courte':
        return '<div>' +
          '<input type="text" class="trou" data-courte="' + id + '" value="' + esc(rep || '') + '" ' +
          'placeholder="Votre réponse en un mot ou une courte expression" autocomplete="off" spellcheck="false" ' +
          'style="width:100%;padding:.65rem .7rem;border:2px solid var(--gris-200);border-radius:6px;font-size:.92rem;min-height:2.75rem">' +
          (q.aide ? '<p class="texte-petit" style="margin:.4rem 0 0">' + q.aide + '</p>' : '') +
          '</div>';

      /* ---------- TYPE 10 : ANALYSE OUVERTE (grille) ---------- */
      case 'ouverte':
        return '<div>' +
          '<p class="texte-petit" style="margin-bottom:.4rem">Rédigez votre réponse, puis comparez-la à la grille de critères. ' +
          '<strong>Aucune note automatique</strong> : c\'est vous qui évaluez.</p>' +
          '<textarea class="reponse-libre" data-ouverte="' + id + '" placeholder="Votre réponse…">' + esc(rep || '') + '</textarea></div>';

      /* ---------- TYPE 11 : COMPLÉTER UN PROGRAMME ---------- */
      case 'completer-programme': {
        let src = q.code;
        q.trous.forEach(function (t, i) {
          const val = rep && rep[i] !== undefined ? esc(rep[i]) : '';
          src = src.replace('{{' + i + '}}',
            '<input type="text" class="trou" data-trou="' + id + '" data-index="' + i + '" value="' + val + '" ' +
            'placeholder="?" autocomplete="off" spellcheck="false" ' +
            'style="width:' + Math.max(5, (Array.isArray(t.reponses) ? t.reponses[0] : t.reponse).length + 1.5) + 'ch;' +
            'font-family:var(--mono);font-size:.85rem;padding:.15rem .35rem;border:2px solid #7fb3ff;border-radius:4px;' +
            'background:#16263a;color:#fff">');
        });
        return '<div class="bloc-code" style="margin:.6rem 0"><div class="entete-code">' +
               '<span class="nom-fichier">' + esc(q.codeFichier || 'Programme à compléter') + '</span></div>' +
               '<pre style="white-space:pre-wrap;word-break:break-word"><code style="white-space:pre-wrap">' + src + '</code></pre></div>';
      }

      default:
        return '<p>Type de question non pris en charge : ' + esc(q.type) + '</p>';
    }
  }

  /* ====================================================================== */
  /* 3. Correction d'une question                                            */
  /* ====================================================================== */

  /** Renvoie { points: number, sur: number, verdict: 'bon'|'moyen'|'mauvais', detail: html } */
  function corriger(q) {
    const rep = etat.reponses[q.id];
    const sur = q.points;
    let points = 0, detail = '', verdict = 'mauvais';

    switch (q.type) {

      case 'qcm': case 'lecture-code': case 'detection-erreur': {
        if (rep === undefined || rep === null) {
          detail = 'Aucune réponse donnée.';
          break;
        }
        const bonne = q.choix.findIndex(function (c) { return c.correcte; });
        if (rep === bonne) { points = sur; verdict = 'bon'; }
        detail = '<dt>Bonne réponse</dt><dd>' + q.choix[bonne].texte + '</dd>';
        if (rep !== bonne) {
          detail += '<dt>Votre réponse</dt><dd>' + q.choix[rep].texte + '</dd>';
        }
        break;
      }

      case 'vrai-faux': {
        if (rep === undefined || rep === null) { detail = 'Aucune réponse donnée.'; break; }
        if (rep === q.reponse) { points = sur; verdict = 'bon'; }
        detail = '<dt>Bonne réponse</dt><dd>' + (q.reponse ? 'Vrai' : 'Faux') + '</dd>';
        if (rep !== q.reponse) detail += '<dt>Votre réponse</dt><dd>' + (rep ? 'Vrai' : 'Faux') + '</dd>';
        break;
      }

      case 'qcm-multiple': {
        const attendues = q.choix.map(function (c, i) { return c.correcte ? i : -1; }).filter(function (i) { return i >= 0; });
        const donnees = Array.isArray(rep) ? rep.slice().sort() : [];
        const egales = donnees.length === attendues.length && donnees.every(function (v, i) { return v === attendues[i]; });
        if (egales) { points = sur; verdict = 'bon'; }
        else {
          // Crédit partiel : on retire les fausses positives et on compte les bonnes trouvées
          const bonnesTrouvees = donnees.filter(function (d) { return attendues.indexOf(d) !== -1; }).length;
          const fausses = donnees.filter(function (d) { return attendues.indexOf(d) === -1; }).length;
          const brut = (bonnesTrouvees - fausses) / attendues.length;
          points = Math.max(0, Math.round(brut * sur * 2) / 2);   // arrondi au demi-point
          verdict = points > 0 ? 'moyen' : 'mauvais';
        }
        detail = '<dt>Réponses attendues</dt><dd>' +
          attendues.map(function (i) { return q.choix[i].texte; }).join('<br>') + '</dd>';
        break;
      }

      case 'appariement': {
        const donnees = rep || {};
        let bonnes = 0;
        q.paires.forEach(function (p, i) {
          if (String(donnees[i]) === String(i)) bonnes++;
        });
        points = Math.round((bonnes / q.paires.length) * sur * 2) / 2;
        verdict = bonnes === q.paires.length ? 'bon' : (bonnes > 0 ? 'moyen' : 'mauvais');
        detail = '<dt>Correspondances exactes</dt><dd>' +
          q.paires.map(function (p) { return p.gauche + ' → ' + p.droite; }).join('<br>') + '</dd>' +
          '<dt>Résultat</dt><dd>' + bonnes + ' / ' + q.paires.length + ' correctes</dd>';
        break;
      }

      case 'texte-a-trous': case 'completer-programme': {
        const donnees = rep || {};
        let bonnes = 0;
        const lignes = [];
        q.trous.forEach(function (t, i) {
          const attendus = Array.isArray(t.reponses) ? t.reponses : [t.reponse];
          const donnee = normaliser(donnees[i] === undefined ? '' : donnees[i]);
          const ok = donnees[i] !== undefined && donnees[i] !== '' &&
                     attendus.some(function (a) { return normaliser(a) === donnee; });
          if (ok) bonnes++;
          lignes.push((ok ? '✅' : '❌') + ' Trou ' + (i + 1) + ' — attendu : <code>' + esc(attendus[0]) + '</code>' +
                      (donnees[i] ? ' — vous : <code>' + esc(donnees[i]) + '</code>' : ''));
        });
        points = Math.round((bonnes / q.trous.length) * sur * 2) / 2;
        verdict = bonnes === q.trous.length ? 'bon' : (bonnes > 0 ? 'moyen' : 'mauvais');
        detail = '<dt>Détail</dt><dd>' + lignes.join('<br>') + '</dd>';
        break;
      }

      case 'ordre': {
        const ordreDonne = rep && rep.ordre ? rep.ordre : [];
        const bonnesPositions = ordreDonne.filter(function (v, i) { return v === i; }).length;
        points = Math.round((bonnesPositions / q.elements.length) * sur * 2) / 2;
        verdict = bonnesPositions === q.elements.length ? 'bon' : (bonnesPositions > 0 ? 'moyen' : 'mauvais');
        detail = '<dt>Ordre correct</dt><dd>' +
          q.elements.map(function (e, i) { return (i + 1) + '. ' + e; }).join('<br>') + '</dd>';
        break;
      }

      case 'reponse-courte': {
        const donnee = normaliser(rep || '');
        if (!donnee) { detail = 'Aucune réponse donnée.'; break; }
        const ok = q.accepte.some(function (a) { return normaliser(a) === donnee; });
        const proche = !ok && q.accepte.some(function (a) {
          const na = normaliser(a);
          return na.indexOf(donnee) !== -1 || donnee.indexOf(na) !== -1;
        });
        if (ok) { points = sur; verdict = 'bon'; }
        else if (proche) { points = Math.round(sur * 0.5 * 2) / 2; verdict = 'moyen'; }
        detail = '<dt>Réponses acceptées</dt><dd>' + q.accepte.map(esc).join(' · ') + '</dd>';
        if (proche && !ok) detail += '<dt>Remarque</dt><dd>Votre formulation est proche mais imprécise. Les réponses acceptées sont celles listées ci-dessus.</dd>';
        break;
      }

      case 'ouverte': {
        // Pas de note automatique : auto-évaluation sur grille
        verdict = 'moyen';
        points = 0;   // compté à part
        detail = '<dt>Grille de critères (auto-évaluation)</dt><dd><ul style="margin:.3rem 0 0;padding-left:1.2em">' +
          q.criteres.map(function (c) { return '<li>' + c + '</li>'; }).join('') + '</ul></dd>' +
          '<dt>Réponse attendue (repères)</dt><dd>' + q.reponseModele + '</dd>';
        break;
      }
    }

    if (q.explication) {
      detail += '<dt>Pourquoi</dt><dd>' + q.explication + '</dd>';
    }
    if (q.reference) {
      detail += '<dt>Référence</dt><dd class="texte-petit">' + q.reference + '</dd>';
    }

    // Les questions ouvertes sont exclues du barème automatique
    if (q.type === 'ouverte') points = 0;

    return { points: points, sur: sur, verdict: verdict, detail: detail };
  }

  /* ====================================================================== */
  /* 4. Affichage de la correction                                           */
  /* ====================================================================== */
  function afficherCorrection(q) {
    const carte = $('#q_' + q.id);
    if (!carte) return;
    const ancienne = $('.correction', carte);
    if (ancienne) ancienne.remove();

    const r = corriger(q);
    const div = document.createElement('div');
    div.className = 'correction';
    let verdictTxt, verdictCls;
    if (q.type === 'ouverte') { verdictTxt = 'À évaluer vous-même'; verdictCls = 'moyen'; }
    else if (r.verdict === 'bon') { verdictTxt = 'Correct — ' + r.points + '/' + r.sur; verdictCls = 'bon'; }
    else if (r.verdict === 'moyen') { verdictTxt = 'Partiellement correct — ' + r.points + '/' + r.sur; verdictCls = 'moyen'; }
    else { verdictTxt = 'Incorrect — ' + r.points + '/' + r.sur; verdictCls = 'mauvais'; }

    div.innerHTML = '<span class="verdict ' + verdictCls + '">' + verdictTxt + '</span>' +
                    '<dl>' + r.detail + '</dl>';
    carte.appendChild(div);

    carte.classList.remove('correcte', 'incorrecte', 'partielle');
    if (r.verdict === 'bon') carte.classList.add('correcte');
    else if (r.verdict === 'moyen') carte.classList.add('partielle');
    else carte.classList.add('incorrecte');

    // Colorer les choix (QCM simple / vrai-faux)
    if (q.type === 'qcm' || q.type === 'lecture-code' || q.type === 'detection-erreur' || q.type === 'vrai-faux') {
      $$('.choix label', carte).forEach(function (lab, i) {
        lab.classList.remove('est-correcte', 'est-fausse', 'est-choisie-fausse');
        const estBonne = (q.type === 'vrai-faux') ? (i === (q.reponse ? 0 : 1)) : q.choix[i].correcte;
        const input = $('input', lab);
        if (estBonne) lab.classList.add('est-correcte');
        else if (input && input.checked) lab.classList.add('est-choisie-fausse');
      });
    }
    // Colorer les choix multiples
    if (q.type === 'qcm-multiple') {
      $$('.choix label', carte).forEach(function (lab, i) {
        lab.classList.remove('est-correcte', 'est-fausse');
        const input = $('input', lab);
        if (q.choix[i].correcte) lab.classList.add('est-correcte');
        else if (input && input.checked) lab.classList.add('est-fausse');
      });
    }

    // Désactiver les contrôles une fois corrigés
    $$('input, select, textarea, button.btn-deplacer', carte).forEach(function (el) { el.disabled = true; });
  }

  /* ====================================================================== */
  /* 5. Calcul de la note                                                    */
  /* ====================================================================== */
  function calculerNote() {
    let total = 0, obtenu = 0, ouvertes = [];
    const parNiveau = {};

    etat.questions.forEach(function (q) {
      // Les questions ouvertes ne sont PAS notées automatiquement :
      // elles sont donc exclues du barème, sinon la note ne pourrait jamais atteindre 20.
      if (q.type === 'ouverte') {
        ouvertes.push(q);
        return;
      }
      const r = corriger(q);
      total += q.points;
      obtenu += r.points;

      if (!parNiveau[q.niveau]) parNiveau[q.niveau] = { obtenu: 0, total: 0 };
      parNiveau[q.niveau].total += q.points;
      parNiveau[q.niveau].obtenu += r.points;
    });

    // Note sur 20 proportionnelle au barème effectif
    const note = total > 0 ? (obtenu / total) * 20 : 0;
    return {
      obtenu: Math.round(obtenu * 100) / 100,
      total: total,
      note: Math.round(note * 2) / 2,          // arrondi au demi-point
      parNiveau: parNiveau,
      ouvertes: ouvertes
    };
  }

  function mention(note) {
    if (note >= 18) return 'Excellent';
    if (note >= 16) return 'Très bien';
    if (note >= 14) return 'Bien';
    if (note >= 12) return 'Assez bien';
    if (note >= 10) return 'Passable — le minimum est acquis';
    if (note >= 8) return 'Insuffisant — à consolider';
    return 'Très insuffisant — reprendre le cours';
  }

  /* ====================================================================== */
  /* 6. Rendu complet du quiz                                                */
  /* ====================================================================== */
  function rendreQuiz() {
    const zone = $('#zone-questions');
    if (!zone) return;

    if (!etat.questions.length) {
      zone.innerHTML = '<p class="texte-petit centre" style="padding:2rem 0">Aucune question pour ce filtre.</p>';
      return;
    }

    zone.innerHTML = etat.questions.map(function (q, idx) {
      return '<article class="question" id="q_' + q.id + '" data-niveau="' + q.niveau + '">' +
        '<div class="entete-question">' +
          '<span class="num-question">Q' + (idx + 1) + '</span>' +
          '<span class="niveau-q n' + q.niveau + '">Niveau ' + q.niveau + '</span>' +
          '<span class="texte-petit" style="margin-left:auto">' + q.points + ' pt' + (q.points > 1 ? 's' : '') + '</span>' +
        '</div>' +
        '<div class="corps-question">' + rendreEnonce(q) + rendreCorps(q) + '</div>' +
        (etat.mode === 'entrainement' && q.indice ? '<div class="indice" hidden><strong>Indice :</strong> ' + q.indice + '</div>' : '') +
        (etat.mode === 'entrainement'
          ? '<div class="actions-question" style="display:flex;gap:.5rem;flex-wrap:wrap;margin-top:.8rem">' +
            '<button type="button" class="btn btn--secondaire btn-valider" data-valider="' + q.id + '" style="padding:.5rem .9rem;min-height:2.5rem;font-size:.85rem">Vérifier</button>' +
            (q.indice ? '<button type="button" class="btn btn--discret btn-indice" data-indice="' + q.id + '" style="padding:.5rem .9rem;min-height:2.5rem;font-size:.85rem">Indice</button>' : '') +
            '</div>'
          : '') +
        '</article>';
    }).join('');

    // Restaurer les corrections déjà révélées (en cas de re-rendu)
    Object.keys(etat.validees).forEach(function (id) {
      if (etat.validees[id]) {
        const q = etat.questions.find(function (x) { return String(x.id) === String(id); });
        if (q) afficherCorrection(q);
      }
    });

    majBarreProgression();
  }

  /* ====================================================================== */
  /* 7. Captation des réponses                                               */
  /* ====================================================================== */
  function installerEcouteurs() {
    const zone = $('#zone-questions');
    if (!zone) return;

    zone.addEventListener('change', function (e) {
      const t = e.target;

      if (t.dataset.q !== undefined && t.type === 'radio') {
        // QCM : la valeur est un indice numérique. Vrai/faux : la valeur est
        // le texte "true" ou "false", que Number() transformerait en NaN
        // (la question ne pouvait alors jamais être juste).
        etat.reponses[t.dataset.q] =
          t.value === 'true'  ? true  :
          t.value === 'false' ? false :
          Number(t.value);
      }
      else if (t.dataset.qmulti !== undefined && t.type === 'checkbox') {
        const id = t.dataset.qmulti;
        if (!Array.isArray(etat.reponses[id])) etat.reponses[id] = [];
        const v = Number(t.value);
        const i = etat.reponses[id].indexOf(v);
        if (t.checked && i === -1) etat.reponses[id].push(v);
        if (!t.checked && i !== -1) etat.reponses[id].splice(i, 1);
      }
      else if (t.dataset.appariement !== undefined) {
        const id = t.dataset.appariement;
        if (!etat.reponses[id]) etat.reponses[id] = {};
        etat.reponses[id][t.dataset.gauche] = t.value;
      }
      majBarreProgression();
    });

    zone.addEventListener('input', function (e) {
      const t = e.target;
      if (t.dataset.trou !== undefined) {
        const id = t.dataset.trou;
        if (!etat.reponses[id]) etat.reponses[id] = {};
        etat.reponses[id][t.dataset.index] = t.value;
      }
      else if (t.dataset.courte !== undefined) {
        etat.reponses[t.dataset.courte] = t.value;
      }
      else if (t.dataset.ouverte !== undefined) {
        etat.reponses[t.dataset.ouverte] = t.value;
      }
      majBarreProgression();
    });

    zone.addEventListener('click', function (e) {
      const t = e.target;

      /* Vérifier une question (mode entraînement) */
      if (t.dataset.valider !== undefined) {
        const id = t.dataset.valider;
        const q = etat.questions.find(function (x) { return String(x.id) === String(id); });
        if (!q) return;
        etat.validees[id] = true;
        afficherCorrection(q);
        majBarreProgression();
        return;
      }

      /* Afficher un indice */
      if (t.dataset.indice !== undefined) {
        const carte = $('#q_' + t.dataset.indice);
        const ind = carte ? $('.indice', carte) : null;
        if (ind) { ind.hidden = !ind.hidden; t.textContent = ind.hidden ? 'Indice' : 'Masquer l\'indice'; }
        return;
      }

      /* Déplacer un élément (remise en ordre) */
      if (t.dataset.ordre !== undefined) {
        const id = t.dataset.ordre;
        const pos = Number(t.dataset.pos);
        const dir = Number(t.dataset.dir);
        if (!etat.reponses[id]) {
          // On part de l'ordre RÉELLEMENT affiché, mémorisé au rendu
          etat.reponses[id] = { ordre: (etat.ordresAffiches[id] || []).slice() };
        }
        const arr = etat.reponses[id].ordre;
        const cible = pos + dir;
        if (cible < 0 || cible >= arr.length) return;
        const tmp = arr[pos]; arr[pos] = arr[cible]; arr[cible] = tmp;
        rendreCarte(id);
        return;
      }
    });
  }

  /** Re-rend une seule carte de question sans toucher aux autres */
  function rendreCarte(id) {
    const q = etat.questions.find(function (x) { return String(x.id) === String(id); });
    const carte = $('#q_' + id);
    if (!q || !carte) return;
    const corps = $('.corps-question', carte);
    if (corps) corps.innerHTML = rendreEnonce(q) + rendreCorps(q);
    if (etat.validees[id]) afficherCorrection(q);
  }

  /* ====================================================================== */
  /* 8. Barre de progression du quiz                                         */
  /* ====================================================================== */
  function majBarreProgression() {
    const barre = $('#barre-quiz');
    const texte = $('#compteur-quiz');
    if (!barre && !texte) return;

    let repondues = 0;
    etat.questions.forEach(function (q) {
      const r = etat.reponses[q.id];
      let fait = false;
      if (q.type === 'qcm' || q.type === 'vrai-faux' || q.type === 'lecture-code' || q.type === 'detection-erreur') {
        fait = r !== undefined && r !== null;
      } else if (q.type === 'qcm-multiple') {
        fait = Array.isArray(r) && r.length > 0;
      } else if (q.type === 'appariement') {
        fait = r && Object.keys(r).length === q.paires.length;
      } else if (q.type === 'texte-a-trous' || q.type === 'completer-programme') {
        fait = r && Object.keys(r).length === q.trous.length;
      } else if (q.type === 'ordre') {
        fait = !!r;
      } else {
        fait = typeof r === 'string' && r.trim() !== '';
      }
      if (fait) repondues++;
      const carte = $('#q_' + q.id);
      if (carte) carte.dataset.repondu = fait ? '1' : '0';
    });

    const pct = etat.questions.length ? (repondues / etat.questions.length) * 100 : 0;
    if (barre) barre.style.width = pct + '%';
    if (texte) texte.textContent = repondues + ' / ' + etat.questions.length + ' traitée' + (repondues > 1 ? 's' : '');
  }

  /* ====================================================================== */
  /* 9. Terminer le quiz                                                     */
  /* ====================================================================== */
  function terminer() {
    // En mode évaluation : on révèle toutes les corrections d'un coup
    etat.questions.forEach(function (q) {
      etat.validees[q.id] = true;
      afficherCorrection(q);
    });
    etat.terminee = true;

    const res = calculerNote();
    const zone = $('#zone-resultat');
    if (zone) {
      const niveauxLibelles = {
        1: 'Niveau 1 — Connaissance',
        2: 'Niveau 2 — Compréhension',
        3: 'Niveau 3 — Application',
        4: 'Niveau 4 — Analyse'
      };
      let grille = '';
      Object.keys(res.parNiveau).sort().forEach(function (n) {
        const d = res.parNiveau[n];
        grille += '<div><strong>' + Math.round(d.obtenu * 10) / 10 + '/' + d.total + '</strong>' +
                  niveauxLibelles[n] + '</div>';
      });

      zone.innerHTML =
        '<div class="resultat-quiz">' +
          '<div class="note">' + res.note.toString().replace('.', ',') + '<small>/20</small></div>' +
          '<div class="mention">' + mention(res.note) + '</div>' +
          '<div class="detail">' + Math.round(res.obtenu * 10) / 10 + ' points sur ' + res.total +
            ' — mode ' + (etat.mode === 'entrainement' ? 'entraînement' : 'évaluation') + '</div>' +
          '<div class="grille-resultats">' + grille + '</div>' +
          (res.ouvertes.length
            ? '<p class="texte-petit" style="margin-top:1rem">⚠️ ' + res.ouvertes.length +
              ' question(s) ouverte(s) ne sont pas notées automatiquement : évaluez-vous avec la grille de critères affichée dans la correction.</p>'
            : '') +
        '</div>';

      zone.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }

    enregistrerHistorique(res);
    afficherHistorique();
  }

  /* ====================================================================== */
  /* 10. Historique                                                          */
  /* ====================================================================== */
  function enregistrerHistorique(res) {
    const entree = {
      date: new Date().toISOString(),
      chapitre: (document.body.dataset.chapitre || '1'),
      mode: etat.mode,
      niveau: etat.niveauFiltre,
      note: res.note,
      obtenu: res.obtenu,
      total: res.total,
      nbQuestions: etat.questions.length,
      parNiveau: res.parNiveau
    };
    const h = lireHistorique();
    h.unshift(entree);
    // On conserve les 60 dernières tentatives
    const r = ecrireHistorique(h.slice(0, 60));
    if (!r.ok) signalerStockage(r.raison);
    return entree;
  }

  function signalerStockage(raison) {
    const zone = $('#avis-stockage');
    if (!zone) return;
    zone.hidden = false;
    zone.textContent = raison === 'quota'
      ? '⚠️ Le stockage du navigateur est plein : l\'historique n\'a pas pu être enregistré. Exportez puis effacez d\'anciennes tentatives.'
      : '⚠️ Le stockage du navigateur est indisponible (mode navigation privée ou restriction file://). Votre historique ne sera pas conservé après la fermeture. Utilisez « Exporter mes résultats ».';
  }

  function afficherHistorique() {
    const zone = $('#zone-historique');
    if (!zone) return;
    const h = lireHistorique();

    if (!STOCKAGE_DISPO) {
      zone.innerHTML = '<tr><td colspan="5" class="vide">Stockage indisponible sur ce navigateur — l\'historique ne peut pas être conservé.</td></tr>';
      return;
    }
    if (!h.length) {
      zone.innerHTML = '<tr><td colspan="5" class="vide">Aucune tentative enregistrée pour le moment.</td></tr>';
      return;
    }

    zone.innerHTML = h.map(function (t) {
      const d = new Date(t.date);
      const dateTxt = isNaN(d.getTime()) ? '—' :
        d.toLocaleDateString('fr-FR') + ' ' + d.toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' });
      const niveauTxt = t.niveau === 0 ? 'tous' : 'niv. ' + t.niveau;
      return '<tr>' +
        '<td class="nowrap">' + esc(dateTxt) + '</td>' +
        '<td>' + esc(t.mode) + '</td>' +
        '<td>' + esc(niveauTxt) + '</td>' +
        '<td class="center">' + t.nbQuestions + '</td>' +
        '<td class="center"><strong>' + String(t.note).replace('.', ',') + '/20</strong></td>' +
        '</tr>';
    }).join('');
  }

  /* ====================================================================== */
  /* 11. Export / import                                                     */
  /* ====================================================================== */
  function exporter() {
    const donnees = {
      application: 'ESPACE-APPRENTISSAGE-JAVA',
      version: 1,
      exporteLe: new Date().toISOString(),
      historique: lireHistorique()
    };
    const json = JSON.stringify(donnees, null, 2);
    const nom = 'resultats-java-' + new Date().toISOString().slice(0, 10) + '.json';

    try {
      const blob = new Blob([json], { type: 'application/json' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = nom;
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      setTimeout(function () { URL.revokeObjectURL(url); }, 1000);
      annoncer('Export généré : ' + nom);
    } catch (e) {
      // Repli : afficher le JSON dans une zone de texte sélectionnable
      const zone = $('#zone-export-manuel');
      if (zone) {
        zone.hidden = false;
        const ta = $('#texte-export', zone);
        if (ta) { ta.value = json; ta.select(); }
        annoncer('Téléchargement impossible ici : copiez le texte affiché.');
      }
    }
  }

  function annoncer(msg) {
    const z = $('#avis-quiz');
    if (!z) { return; }
    z.hidden = false;
    z.textContent = msg;
    setTimeout(function () { z.hidden = true; }, 5000);
  }

  function importer(fichier) {
    if (!fichier) return;
    const lecteur = new FileReader();
    lecteur.onload = function () {
      let donnees;
      try {
        donnees = JSON.parse(lecteur.result);
      } catch (e) {
        alert('Fichier illisible : ce n\'est pas un JSON valide.');
        return;
      }

      if (!donnees || !Array.isArray(donnees.historique)) {
        alert('Format inattendu : la clé « historique » est absente ou n\'est pas une liste.');
        return;
      }

      // Validation minimale de chaque entrée
      const valides = donnees.historique.filter(function (t) {
        return t && typeof t.note === 'number' && typeof t.date === 'string';
      });
      if (!valides.length) {
        alert('Aucune entrée exploitable dans ce fichier.');
        return;
      }
      if (valides.length !== donnees.historique.length) {
        if (!confirm((donnees.historique.length - valides.length) + ' entrée(s) invalide(s) seront ignorée(s). Continuer ?')) return;
      }

      // ⚠️ Confirmation explicite avant écrasement
      const actuels = lireHistorique();
      const msg = actuels.length
        ? 'Vous avez ' + actuels.length + ' tentative(s) enregistrée(s).\n\n' +
          'L\'import de ' + valides.length + ' tentative(s) VA ÉCRASER cet historique.\n\n' +
          'Voulez-vous vraiment remplacer ?\n\n' +
          '(Annuler conserve votre historique actuel.)'
        : 'Importer ' + valides.length + ' tentative(s) dans l\'historique ?';
      if (!confirm(msg)) return;

      const r = ecrireHistorique(valides);
      if (!r.ok) {
        alert('Import impossible : ' + (r.raison === 'quota'
          ? 'le stockage du navigateur est plein.'
          : 'le stockage du navigateur est indisponible (navigation privée ?).'));
        return;
      }
      afficherHistorique();
      annoncer('✓ ' + valides.length + ' tentative(s) importée(s).');
    };
    lecteur.onerror = function () { alert('Impossible de lire le fichier.'); };
    lecteur.readAsText(fichier);
  }

  function effacerHistorique() {
    const actuels = lireHistorique();
    if (!actuels.length) { annoncer('Aucune tentative à effacer.'); return; }
    if (!confirm('Effacer définitivement les ' + actuels.length + ' tentative(s) enregistrée(s) sur cet appareil ?\n\n' +
                 'Cette action est irréversible. Pensez à exporter avant.')) return;
    ecrireHistorique([]);
    afficherHistorique();
    annoncer('Historique effacé.');
  }

  /* ====================================================================== */
  /* 12. Démarrage du quiz                                                   */
  /* ====================================================================== */
  function demarrerQuiz() {
    etat.reponses = {};
    etat.validees = {};
    etat.ordresAffiches = {};
    etat.terminee = false;
    etat.debut = new Date();

    let pool = etat.banque.slice();
    if (etat.niveauFiltre > 0) {
      pool = pool.filter(function (q) { return q.niveau === etat.niveauFiltre; });
    }

    if (etat.mode === 'evaluation') {
      // Tirage aléatoire, ordre mélangé, pas d'indice
      pool = melanger(pool);
    }
    etat.questions = pool;

    const zoneResultat = $('#zone-resultat');
    if (zoneResultat) zoneResultat.innerHTML = '';

    rendreQuiz();
    if (!etat.ecouteursInstalles) {
      installerEcouteurs();
      etat.ecouteursInstalles = true;
    }

    const btnTerminer = $('#btn-terminer');
    if (btnTerminer) btnTerminer.disabled = false;

    const anc = $('#zone-questions');
    if (anc) anc.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }

  /* ====================================================================== */
  /* 13. Initialisation                                                      */
  /* ====================================================================== */
  function init() {
    if (!document.body.dataset.quiz) return;   // page sans quiz

    // Banque définie par la page : window.BANQUE_QUESTIONS
    etat.banque = Array.isArray(window.BANQUE_QUESTIONS) ? window.BANQUE_QUESTIONS : [];

    if (!etat.banque.length) {
      const z = $('#zone-questions');
      if (z) z.innerHTML = '<p class="correction">Aucune question chargée : la banque est vide.</p>';
      return;
    }

    // Contrôle de cohérence du barème (signalé, jamais masqué)
    const somme = etat.banque.reduce(function (s, q) {
      return s + (q.type === 'ouverte' ? 0 : q.points);
    }, 0);
    const nbOuvertes = etat.banque.filter(function (q) { return q.type === 'ouverte'; }).length;
    const info = $('#info-bareme');
    if (info) {
      info.textContent = etat.banque.length + ' questions · ' + somme +
        ' points notés automatiquement · note ramenée sur 20' +
        (nbOuvertes ? ' · ' + nbOuvertes + ' question(s) ouverte(s) hors barème' : '');
    }

    // Mode
    $$('.quiz-mode button').forEach(function (b) {
      b.addEventListener('click', function () {
        etat.mode = b.dataset.mode;
        $$('.quiz-mode button').forEach(function (x) {
          x.setAttribute('aria-pressed', x === b ? 'true' : 'false');
        });
        const expl = $('#explication-mode');
        if (expl) {
          expl.textContent = etat.mode === 'entrainement'
            ? 'Entraînement : chaque question est corrigée dès que vous cliquez sur « Vérifier ». Les indices sont disponibles. Prenez votre temps.'
            : 'Évaluation : aucune correction avant la fin. Les questions sont mélangées. Cliquez sur « Terminer et voir ma note » quand vous avez fini.';
        }
      });
    });

    // Filtre de niveau
    const selNiveau = $('#filtre-niveau');
    if (selNiveau) {
      selNiveau.addEventListener('change', function () {
        etat.niveauFiltre = Number(selNiveau.value);
      });
    }

    // Bouton démarrer
    const btnDemarrer = $('#btn-demarrer');
    if (btnDemarrer) {
      btnDemarrer.addEventListener('click', function () {
        if (etat.terminee) {
          if (!confirm('Une évaluation est terminée. Démarrer une nouvelle série ?')) return;
        }
        demarrerQuiz();
      });
    }

    // Bouton terminer
    const btnTerminer = $('#btn-terminer');
    if (btnTerminer) {
      btnTerminer.disabled = true;
      btnTerminer.addEventListener('click', function () {
        const restantes = etat.questions.filter(function (q) { return $('#q_' + q.id).dataset.repondu !== '1'; }).length;
        if (restantes > 0) {
          if (!confirm(restantes + ' question(s) sans réponse seront comptées comme fausses.\n\nTerminer quand même ?')) return;
        }
        terminer();
      });
    }

    // Export / import / effacement
    const btnExport = $('#btn-exporter');
    if (btnExport) btnExport.addEventListener('click', exporter);

    const champImport = $('#champ-import');
    if (champImport) {
      champImport.addEventListener('change', function () {
        importer(champImport.files[0]);
        champImport.value = '';    // permet de réimporter le même fichier
      });
    }

    const btnEffacer = $('#btn-effacer');
    if (btnEffacer) btnEffacer.addEventListener('click', effacerHistorique);

    const btnCopierExport = $('#btn-copier-export');
    if (btnCopierExport) {
      btnCopierExport.addEventListener('click', function () {
        const ta = $('#texte-export');
        if (!ta) return;
        ta.select();
        try { document.execCommand('copy'); annoncer('✓ Copié dans le presse-papiers.'); }
        catch (e) { alert('Copie impossible : sélectionnez le texte manuellement.'); }
      });
    }

    afficherHistorique();
    if (!STOCKAGE_DISPO) signalerStockage('indisponible');

    // Exposition pour débogage / extension
    window.EAJ_QUIZ = { etat: etat, corriger: corriger, calculerNote: calculerNote };
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
  } else {
    init();
  }
})();
