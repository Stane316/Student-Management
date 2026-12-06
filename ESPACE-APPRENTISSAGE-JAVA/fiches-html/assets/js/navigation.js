/* ==========================================================================
   navigation.js — interactions de lecture
   Responsabilités :
     1. Barre de progression de lecture
     2. Bouton « retour en haut »
     3. Ouverture / fermeture des sections dépliables (mémorisation)
     4. Bouton « copier » des blocs de code
     5. Coloration syntaxique Java minimale (aucune bibliothèque)
     6. Numérotation des lignes de code
     7. Sommaire actif (surlignage de la section visible)
     8. Accès au sommaire depuis la barre de navigation
   Aucune dépendance externe. Aucune requête réseau.
   ========================================================================== */
(function () {
  'use strict';

  /* ---------------------------------------------------------------- */
  /* Utilitaires                                                       */
  /* ---------------------------------------------------------------- */
  const $  = (s, r) => (r || document).querySelector(s);
  const $$ = (s, r) => Array.prototype.slice.call((r || document).querySelectorAll(s));

  /** Accès à localStorage protégé : certains navigateurs le refusent en file:// */
  const stockage = {
    dispo: (function () {
      try {
        const k = '__test__';
        window.localStorage.setItem(k, '1');
        window.localStorage.removeItem(k);
        return true;
      } catch (e) {
        return false;
      }
    })(),
    lire(cle, defaut) {
      if (!this.dispo) return defaut;
      try {
        const v = window.localStorage.getItem(cle);
        return v === null ? defaut : JSON.parse(v);
      } catch (e) { return defaut; }
    },
    ecrire(cle, valeur) {
      if (!this.dispo) return false;
      try {
        window.localStorage.setItem(cle, JSON.stringify(valeur));
        return true;
      } catch (e) { return false; }
    }
  };

  /* ---------------------------------------------------------------- */
  /* 1. Barre de progression de lecture                                */
  /* ---------------------------------------------------------------- */
  function initBarreLecture() {
    const barre = $('.barre-lecture');
    if (!barre) return;
    let planifie = false;

    function maj() {
      const h = document.documentElement;
      const total = h.scrollHeight - h.clientHeight;
      const ratio = total > 0 ? (h.scrollTop || document.body.scrollTop) / total : 0;
      barre.style.width = Math.min(100, Math.max(0, ratio * 100)) + '%';
      planifie = false;
    }
    window.addEventListener('scroll', function () {
      if (!planifie) { planifie = true; window.requestAnimationFrame(maj); }
    }, { passive: true });
    maj();
  }

  /* ---------------------------------------------------------------- */
  /* 2. Bouton retour en haut                                          */
  /* ---------------------------------------------------------------- */
  function initRetourHaut() {
    const btn = $('.retour-haut');
    if (!btn) return;
    window.addEventListener('scroll', function () {
      btn.classList.toggle('visible', window.scrollY > 600);
    }, { passive: true });
    btn.addEventListener('click', function () {
      window.scrollTo({ top: 0, behavior: 'smooth' });
    });
  }

  /* ---------------------------------------------------------------- */
  /* 3. Sections dépliables : mémoriser l'état ouvert/fermé            */
  /* ---------------------------------------------------------------- */
  function initDepliables() {
    const cle = 'eaj_depliables_' + (document.body.dataset.page || 'page');
    const etats = stockage.lire(cle, {});
    const tous = $$('details[id]');

    tous.forEach(function (d) {
      if (Object.prototype.hasOwnProperty.call(etats, d.id)) {
        d.open = !!etats[d.id];
      }
      d.addEventListener('toggle', function () {
        etats[d.id] = d.open;
        stockage.ecrire(cle, etats);
      });
    });

    // Ouvrir automatiquement le niveau 1 (l'essentiel) des notions
    $$('details.niveau--1').forEach(function (d) {
      if (!Object.prototype.hasOwnProperty.call(etats, d.id)) d.open = true;
    });
  }

  /* ---------------------------------------------------------------- */
  /* 4. Bouton « copier » sur les blocs de code                        */
  /* ---------------------------------------------------------------- */
  function initCopier() {
    $$('.bloc-code').forEach(function (bloc) {
      const pre = $('pre', bloc);
      const btn = $('.btn-copier', bloc);
      if (!pre || !btn) return;

      btn.addEventListener('click', function () {
        // On restitue le texte SANS les numéros de ligne ni les balises de couleur
        const lignes = $$('.ln', pre);
        let texte;
        if (lignes.length) {
          texte = lignes.map(function (l) {
            // .ln contient éventuellement des spans de coloration
            return l.textContent;
          }).join('\n');
        } else {
          texte = pre.textContent;
        }

        function ok() {
          const avant = btn.textContent;
          btn.textContent = '✓ Copié';
          btn.dataset.etat = 'ok';
          setTimeout(function () {
            btn.textContent = avant;
            delete btn.dataset.etat;
          }, 1600);
        }

        if (navigator.clipboard && navigator.clipboard.writeText) {
          navigator.clipboard.writeText(texte).then(ok).catch(function () { repli(texte, ok); });
        } else {
          repli(texte, ok);
        }
      });
    });

    /** Repli pour file:// ou navigateurs anciens */
    function repli(texte, cb) {
      const ta = document.createElement('textarea');
      ta.value = texte;
      ta.setAttribute('readonly', '');
      ta.style.position = 'fixed';
      ta.style.left = '-9999px';
      document.body.appendChild(ta);
      ta.select();
      try { document.execCommand('copy'); cb(); } catch (e) { alert('Copie impossible sur ce navigateur.'); }
      document.body.removeChild(ta);
    }
  }

  /* ---------------------------------------------------------------- */
  /* 5. Coloration syntaxique Java minimale                            */
  /* ---------------------------------------------------------------- */
  const MOTS_CLES = ('abstract assert boolean break byte case catch char class const continue default do double else ' +
    'enum extends final finally float for goto if implements import instanceof int interface long native new ' +
    'package private protected public return short static strictfp super switch synchronized this throw throws ' +
    'transient try void volatile while var record yield sealed permits ' +
    'ALTER AND AS BY CREATE DATABASE DELETE DESC DISTINCT DROP FROM GROUP HAVING IN INNER INSERT INTO ' +
    'IS JOIN LEFT LIKE LIMIT NOT NULL ON OR ORDER OUTER PRIMARY REFERENCES SELECT SET TABLE UNION UNIQUE ' +
    'UPDATE USE VALUES WHERE CHECK CONSTRAINT ENGINE AUTO_INCREMENT').split(' ');
  const TYPES = ('String Integer Double Float Long Boolean Character Object List ArrayList Map HashMap Set HashSet ' +
    'Optional Connection PreparedStatement Statement ResultSet DriverManager SQLException Exception ' +
    'JFrame JPanel JButton JLabel JTextField JTextArea JTable JScrollPane JSplitPane JTabbedPane JComboBox ' +
    'JList JCheckBox JRadioButton ButtonGroup JOptionPane JDialog JFileChooser JProgressBar JSlider JSpinner ' +
    'BorderLayout FlowLayout GridLayout BoxLayout CardLayout GridBagLayout GridBagConstraints Insets ' +
    'ActionListener MouseAdapter WindowAdapter SwingWorker Timer Action AbstractAction DefaultTableModel ' +
    'AbstractTableModel TableRowSorter Graphics Graphics2D Color Font BorderFactory UIManager Properties ' +
    'LocalDate BigDecimal DefaultListModel Component JComponent Container ' +
    'CallableStatement DatabaseMetaData ResultSetMetaData Types Date Time Timestamp ServiceLoader ' +
    'ClassNotFoundException IOException InputStream FileInputStream AbstractAction JMenuItem Frame ' +
    'ExecutorService Collections Arrays Function Consumer Runnable Thread RuntimeException ' +
    'ExceptionInInitializerError NoSuchElementException').split(' ');

  const RE_KW   = new RegExp('\\b(' + MOTS_CLES.join('|') + ')\\b', 'g');
  const RE_TYPE = new RegExp('\\b(' + TYPES.join('|') + ')\\b', 'g');

  /**
   * Colore une ligne Java déjà échappée en HTML.
   * Ordre des traitements : chaînes → commentaires → annotations → nombres → types → mots-clés.
   * Les chaînes passent EN PREMIER : sans cela, les « // » d'une URL JDBC
   * (« jdbc:mysql://localhost… ») seraient pris pour un commentaire et
   * colorieraient toute la fin de la ligne.
   * On travaille sur du texte échappé, en protégeant les portions déjà colorées.
   */
  function colorerLigne(texte) {
    // Sécurité : on échappe d'abord
    let s = texte.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');

    const morceaux = [];               // portions déjà traitées, remplacées par des jetons
    // ⚠️ Le jeton ne doit contenir AUCUN chiffre ni lettre : la passe « nombres »
    // puis les passes « types » et « mots-clés » travaillent sur le texte du jeton.
    // Un index numérique serait colorié à son tour, le jeton ne serait plus
    // reconnu à la restitution, et le fragment de code disparaîtrait silencieusement.
    // On encode donc l'index dans un caractère de la zone à usage privé.
    function proteger(html) {
      morceaux.push(html);
      return '\u0000' + String.fromCharCode(0xE000 + morceaux.length - 1) + '\u0000';
    }

    /* Chaînes de caractères (gère les échappements \" ) */
    s = s.replace(/("(?:\\.|[^"\\])*")/g, function (m) {
      return proteger('<span class="tok-str">' + m + '</span>');
    });

    /* Caractères '...' */
    s = s.replace(/('(?:\\.|[^'\\])')/g, function (m) {
      return proteger('<span class="tok-str">' + m + '</span>');
    });

    /* Commentaire de ligne (on s'arrête à la fin de la ligne) */
    s = s.replace(/(\/\/[^\n]*)/g, function (m) {
      return proteger('<span class="tok-com">' + m + '</span>');
    });

    /* Commentaire de bloc, sur une ou plusieurs lignes */
    s = s.replace(/(\/\*[\s\S]*?\*\/)/g, function (m) {
      return proteger('<span class="tok-com">' + m + '</span>');
    });

    /* Annotations */
    s = s.replace(/(@[A-Za-z_][A-Za-z0-9_]*)/g, function (m) {
      return proteger('<span class="tok-ann">' + m + '</span>');
    });

    /* Nombres */
    s = s.replace(/\b(\d+\.?\d*[fFdDlL]?)\b/g, function (m) {
      return proteger('<span class="tok-num">' + m + '</span>');
    });

    /* Types */
    s = s.replace(RE_TYPE, function (m) {
      return proteger('<span class="tok-type">' + m + '</span>');
    });

    /* Mots-clés */
    s = s.replace(RE_KW, function (m) {
      return proteger('<span class="tok-kw">' + m + '</span>');
    });

    /* On restitue les protections (une passe suffit : pas de protection imbriquée) */
    s = s.replace(/\u0000([\uE000-\uF8FF])\u0000/g, function (_, c) {
      return morceaux[c.charCodeAt(0) - 0xE000];
    });

    return s;
  }

  function initColoration() {
    $$('.bloc-code pre code').forEach(function (code) {
      // Le contenu source est dans un <template> ou directement en texte
      const source = code.textContent.replace(/\t/g, '    ');
      const lignes = source.split('\n');

      // On retire une éventuelle ligne vide finale
      if (lignes.length && lignes[lignes.length - 1].trim() === '') lignes.pop();

      code.innerHTML = lignes.map(function (l) {
        return '<span class="ln">' + (l === '' ? '&nbsp;' : colorerLigne(l)) + '</span>';
      }).join('');
      code.parentElement.parentElement.classList.add('avec-num');
    });
  }

  /* ---------------------------------------------------------------- */
  /* 6. Surlignage des lignes indiquées (data-hl="3,4,5")              */
  /* ---------------------------------------------------------------- */
  function initSurlignage() {
    $$('.bloc-code[data-hl]').forEach(function (bloc) {
      const cibles = (bloc.dataset.hl || '').split(',').map(function (n) { return parseInt(n, 10); });
      const lignes = $$('.ln', bloc);
      cibles.forEach(function (n) {
        if (lignes[n - 1]) lignes[n - 1].classList.add('hl');
      });
    });
  }

  /* ---------------------------------------------------------------- */
  /* 7. Sommaire : surligner la section visible                        */
  /* ---------------------------------------------------------------- */
  function initSommaireActif() {
    const liens = $$('.sommaire a[href^="#"]');
    if (!liens.length || !('IntersectionObserver' in window)) return;

    const parId = {};
    liens.forEach(function (a) { parId[a.getAttribute('href').slice(1)] = a; });

    const observateur = new IntersectionObserver(function (entrees) {
      entrees.forEach(function (e) {
        if (e.isIntersecting) {
          liens.forEach(function (a) { a.style.fontWeight = ''; });
          const a = parId[e.target.id];
          if (a) a.style.fontWeight = '700';
        }
      });
    }, { rootMargin: '-15% 0px -75% 0px' });

    $$('section[id]').forEach(function (s) { observateur.observe(s); });
  }

  /* ---------------------------------------------------------------- */
  /* 8. Déplier le sommaire au clic sur un lien interne                */
  /* ---------------------------------------------------------------- */
  function initSommaireAuto() {
    // Si l'URL contient une ancre, on ouvre le sommaire pour situer la notion
    if (window.location.hash) {
      const som = $('details.sommaire');
      if (som) som.open = true;
    }
  }

  /* ---------------------------------------------------------------- */
  /* Démarrage                                                         */
  /* ---------------------------------------------------------------- */
  function demarrer() {
    initColoration();
    initSurlignage();
    initCopier();
    initBarreLecture();
    initRetourHaut();
    initDepliables();
    initSommaireActif();
    initSommaireAuto();

    if (!stockage.dispo) {
      const avis = $('[data-avert-stockage]');
      if (avis) avis.hidden = false;
    }

    // Exposer les utilitaires aux autres scripts
    window.EAJ = {
      stockage: stockage,
      $: $,
      $$: $$
    };
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', demarrer);
  } else {
    demarrer();
  }
})();
