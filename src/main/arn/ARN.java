package arn;

import java.util.AbstractCollection;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;



/**
 * <p>
 * Implantation de l'interface Collection basée sur les arbres binaires de
 * recherche. Les éléments sont ordonnés soit en utilisant l'ordre naturel (cf
 * Comparable) soit avec un Comparator fourni à la création.
 * </p>
 * 
 * <p>
 * Certaines méthodes de AbstractCollection doivent être surchargées pour plus
 * d'efficacité.
 * </p>
 * 
 * @param <E> le type des clés stockées dans l'arbre
 */
public class ARN<E extends Comparable<? super E>> extends AbstractCollection<E> {
  private Noeud racine;
  private Noeud sentinelle;
  private int taille;
  private Comparator<? super E> cmp;

  private enum couleur {
    N, R // N: Noire, R: Rouge
  }

  private class Noeud {
    E cle;
    Noeud gauche;
    Noeud droit;
    Noeud pere;
    public int numGauche = 0;
    public int numDroit = 0;
    couleur couleur;

    Noeud(E cle) {
      couleur = ARN.couleur.N;
      numGauche = 0;
      numDroit = 0;
      this.cle = cle;
      gauche = droit = pere = sentinelle;
    }

    /**
     * Renvoie le noeud contenant la clé minimale du sous-arbre enraciné dans ce
     * noeud
     * 
     * @return le noeud contenant la clé minimale du sous-arbre enraciné dans ce
     *         noeud
     */
    Noeud minimum() {
      Noeud courant = this;
      while (courant.gauche != sentinelle)
        courant = courant.gauche;
      return courant;

    }

    /**
     * Renvoie le successeur de ce noeud
     * 
     * @return le noeud contenant la clé qui suit la clé de ce noeud dans l'ordre
     *         des clés, null si c'es le noeud contenant la plus grande clé
     */
    Noeud suivant() {
      if (droit != sentinelle)
        return droit.minimum();

      Noeud courant = this;
      Noeud parent = pere;
      while (parent != sentinelle && courant == parent.droit) {
        courant = parent;
        parent = parent.pere;
      }
      return parent;
    }
  }

  // Consructeurs

  /**
   * Crée un arbre vide. Les éléments sont ordonnés selon l'ordre naturel
   */
  public ARN() {
    taille = 0;
    sentinelle = new Noeud(null);
    sentinelle.gauche = sentinelle;
    sentinelle.droit = sentinelle;
    sentinelle.pere = sentinelle;
    racine = sentinelle;
    this.cmp = Comparator.naturalOrder();
  }

  /**
   * Crée un arbre vide. Les éléments sont comparés selon l'ordre imposé par le
   * comparateur
   * 
   * @param cmp le comparateur utilisé pour définir l'ordre des éléments
   */
  public ARN(Comparator<? super E> cmp) {
    taille = 0;
    sentinelle = new Noeud(null);
    sentinelle.gauche = sentinelle;
    sentinelle.droit = sentinelle;
    sentinelle.pere = sentinelle;
    racine = sentinelle;
    this.cmp = cmp;
  }

  /**
   * Constructeur par recopie. Crée un arbre qui contient les mêmes éléments que
   * c. L'ordre des éléments est l'ordre naturel.
   * 
   * @param c la collection à copier
   */
  public ARN(Collection<? extends E> c) {
    this();

    if (c != sentinelle) {
      for (E element : c) {
        add(element);
      }
    }
  }

  @Override
  public Iterator<E> iterator() {
    return new ARNIterator();
  }

  @Override
  public int size() {
    return taille;
  }

  @Override
  public boolean add(E e) {
    if (e == null ) {
      // Rejeter les noeuds nulls
      return false;
    }
    Noeud noeud = new Noeud(e);
    ajouter(noeud);
    taille++;
    return true;
  }

  /**
  * Ajoute un nouveau nœud à l'arbre binaire de recherche.
  * <p>
  * Cette méthode insère un nœud donné dans l'arbre tout en respectant
  * les propriétés d'un arbre binaire de recherche ordonné. 
  * Après l'insertion, elle ajuste les relations parent-enfant
  * et initialise les fils gauche et droit du nœud ajouté.
  * Si l'arbre est vide, le nœud inséré devient la racine.
  * </p>
  *
  * @param z le nœud à insérer dans l'arbre
  */
  private void ajouter(Noeud z) {
    Noeud y = sentinelle;
    Noeud x = racine;
    while (x != sentinelle) {
      y = x;
      x = cmp.compare(z.cle, x.cle) < 0 ? x.gauche : x.droit;
    }
    z.pere = y;
    if (y == sentinelle) // arbre vide
      racine = z;
    else if (cmp.compare(z.cle, y.cle) < 0)
      y.gauche = z;
    else
      y.droit = z;
    
    z.gauche = z.droit = sentinelle;
    z.couleur = couleur.R;
    ajouterCorrection(z);
  }

  /**
 * Corrige les propriétés d'un arbre rouge-noir après l'insertion d'un nouveau nœud.
 * <p>
 * Cette méthode garantit que l'arbre respecte les propriétés des arbres rouge-noir 
 * après qu'un nouveau nœud rouge a été inséré. Les corrections suivent trois cas principaux :
 * </p>
 * 
 * <ol>
 *   <li>Cas 1 : L'oncle du nœud est rouge. On recolore le parent, l'oncle et le grand-parent.</li>
 *   <li>Cas 2 : Le nœud inséré est un enfant droit (ou gauche, selon le cas symétrique). Une rotation gauche (ou droite) est effectuée.</li>
 *   <li>Cas 3 : Le nœud inséré est un enfant gauche (ou droit, selon le cas symétrique). Une rotation droite (ou gauche) et une recoloration corrigent l'arbre.</li>
 * </ol>
 * 
 * <p>
 * Les cas sont traités différemment selon que le parent du nœud inséré est un enfant gauche ou droit.
 * Enfin, la méthode s'assure que la racine de l'arbre est toujours noire.
 * </p>
 *
 * @param z le nœud récemment inséré qui nécessite une correction
 */
  private void ajouterCorrection(Noeud z) {
    Noeud y;
    while (z.pere != sentinelle && z.pere.couleur == couleur.R) {
      // (*) La seule propriété RN violée est (4) : z et z.pere sont rouges
      if (z.pere == z.pere.pere.gauche) {
        y = z.pere.pere.droit; // l'oncle de z
        if (y != sentinelle && y.couleur == couleur.R) {
          // cas 1
          z.pere.couleur = couleur.N;
          y.couleur = couleur.N;
          z.pere.pere.couleur = couleur.R;
          z = z.pere.pere;
        } else {
          if (z == z.pere.droit) {
            // cas 2
            z = z.pere;
            rotationGauche(z);
          }
          // cas 3
          z.pere.couleur = couleur.N;
          z.pere.pere.couleur = couleur.R;
          rotationDroite(z.pere.pere);
        }
      } else {
        // idem en miroir, gauche <-> droite
        // cas 1', 2', 3'
        y = z.pere.pere.gauche; // l'oncle de z
        if (y != sentinelle && y.couleur == couleur.R) {
          // cas 1
          z.pere.couleur = couleur.N;
          y.couleur = couleur.N;
          z.pere.pere.couleur = couleur.R;
          z = z.pere.pere;
        } else {
          if (z == z.pere.gauche) {
            // cas 2
            z = z.pere;
            rotationDroite(z);
          }
          // cas 3
          z.pere.couleur = couleur.N;
          z.pere.pere.couleur = couleur.R;
          rotationGauche(z.pere.pere);
        }
      }
    }
    // (**) La seule propriété (potentiellement) violée est (2)
    // if (racine != null)
    racine.couleur = couleur.N;

  }

/**
 * Effectue une rotation gauche sur un nœud dans un arbre rouge-noir.
 * <p>
 * Cette méthode réorganise les liens entre les nœuds pour effectuer une rotation gauche
 * autour du nœud donné. Une rotation gauche est utilisée pour équilibrer l'arbre
 * lorsqu'un sous-arbre droit devient trop lourd.
 * </p>
 * 
 * <p>
 * Les étapes principales incluent :
 * </p>
 * <ul>
 *   <li>Déplacement du sous-arbre gauche du nœud droit (y) pour qu'il devienne le sous-arbre droit du nœud (x).</li>
 *   <li>Réassignation des parents des nœuds concernés.</li>
 *   <li>Mise à jour de la racine de l'arbre si nécessaire.</li>
 *   <li>Appel de la méthode {@code rotationGaucheCorrection()} pour ajuster les compteurs ou d'autres métadonnées.</li>
 * </ul>
 * 
 * <p>
 * Cette opération est une transformation locale qui préserve les propriétés d'ordre
 * d'un arbre binaire de recherche.
 * </p>
 * 
 * @param x le nœud autour duquel la rotation gauche doit être effectuée
 */
  private void rotationGauche(Noeud x) {

    // Appelez rotationGauheCorrection() qui met à jour le numLeft et numRight.
    rotationGauheCorrection(x);

    // Effectue la rotation à gauche comme décrit dans l'algorithme dans le texte du cours.
    Noeud y;
    y = x.droit;
    x.droit = y.gauche;

    // Vérifiez l'existence de y.left et apportez des modifications au pointeur
    if (y.gauche != sentinelle)
      y.gauche.pere = x;
    y.pere = x.pere;

    // le parent de x est nul
    if (x.pere == sentinelle)
      racine = y;


    // x est le fils gauche de son parent
    else if (x.pere.gauche == x)
      x.pere.gauche = y;

    // x est le fils droit de son parent.
    else
      x.pere.droit = y;

    // Fin de la rotation gauche
    y.gauche = x;
    x.pere = y;
  }
  
  /**
   * Corrige les propriétés de l'arbre rouge-noir après une rotation gauche.
   * <p>
   * Cette méthode ajuste les compteurs `numGauche` et `numDroit` des nœuds impliqués
   * en fonction des relations parent-enfant après une rotation gauche. 
   * Les ajustements diffèrent selon quatre cas principaux :
   * </p>
   * 
   * <ul>
   *   <li><b>Cas 1 :</b> Seuls x, x.droit et x.droit.droit existent.</li>
   *   <li><b>Cas 2 :</b> x.droit.gauche existe également.</li>
   *   <li><b>Cas 3 :</b> x.gauche existe également.</li>
   *   <li><b>Cas 4 :</b> x.gauche et x.droit.gauche existent tous deux.</li>
   * </ul>
   * 
   * @param x Le nœud pivot pour la rotation gauche.
   */
  private void rotationGauheCorrection(Noeud x) {
    // Cas 1 : Seuls x, x.droit et x.droit.droit ne sont toujours pas nuls..
    if (x.gauche == sentinelle && x.droit.gauche == sentinelle) {
      x.numGauche = 0;
      x.numDroit = 0;
      x.droit.numGauche = 1;
    }

    // Cas 2 : x.droit.gauche existe également en plus du cas 1
    else if (x.gauche == sentinelle && x.droit.gauche != sentinelle) {
      x.numGauche = 0;
      x.numDroit = 1 + x.droit.gauche.numGauche + x.droit.gauche.numDroit;
      x.droit.numGauche = 2 + x.droit.gauche.numGauche + x.droit.gauche.numDroit;
    }

    // Cas 3 : x.gauche existe également en plus du cas 1
    else if (x.gauche != sentinelle && x.droit.gauche == sentinelle) {
      x.numDroit = 0;
      x.droit.numGauche = 2 + x.gauche.numGauche + x.gauche.numDroit;

    }
    // Cas 4 : x.gauche et x.droit.gauche existent tous deux en plus du cas 1
    else {
      x.numDroit = 1 + x.droit.gauche.numGauche + x.droit.gauche.numDroit;
      x.droit.numGauche = 3 + x.gauche.numGauche + x.gauche.numDroit + x.droit.gauche.numGauche
          + x.droit.gauche.numDroit;
    }

  }

/**
 * Corrige les métadonnées après une rotation gauche dans un arbre rouge-noir.
 * <p>
 * Cette méthode ajuste les compteurs associés aux nœuds (par exemple, {@code numGauche} et {@code numDroit}) 
 * après une rotation gauche pour garantir que ces valeurs restent cohérentes avec la nouvelle structure de l'arbre.
 * Les corrections tiennent compte des différentes configurations des sous-arbres gauche et droit.
 * </p>
 * 
 * <p>
 * Les cas principaux pris en charge :
 * </p>
 * <ul>
 *   <li>Cas 1 : Le nœud gauche de x et le nœud gauche de x.droit sont des sentinelles.</li>
 *   <li>Cas 2 : Le nœud gauche de x est une sentinelle, mais le nœud gauche de x.droit existe.</li>
 *   <li>Cas 3 : Le nœud gauche de x existe, mais le nœud gauche de x.droit est une sentinelle.</li>
 *   <li>Cas 4 : Les nœuds gauche de x et de x.droit existent tous les deux.</li>
 * </ul>
 * 
 * <p>
 * Cette méthode est appelée automatiquement par {@code rotationGauche()} pour garantir 
 * l'intégrité des informations associées aux nœuds après une rotation.
 * </p>
 * 
 * @param x le nœud pivot de la rotation gauche
 */
  private void rotationDroite(Noeud y) {

    // Appelez rotationDroiteCorrection pour ajuster les valeurs numDroit et numGauche
    rotationDroiteCorrection(y);

    // Effectue la rotation comme décrit dans le texte du cours.
    Noeud x = y.gauche;
    if (x != sentinelle) {
      y.gauche = x.droit;

      if (x.droit != sentinelle)
        x.droit.pere = y;
      x.pere = y.pere;

      // Vérifie l'existence de x.droit
      if (x.droit != sentinelle)
        x.droit.pere = y;
      x.pere = y.pere;

      // y.pere est nul
      if (y.pere == sentinelle)
        racine = x;

      // y est fils droit de son pere
      else if (y.pere.droit == y)
        y.pere.droit = x;

      // y est fils gauche de son pere
      else
        y.pere.gauche = x;
      x.droit = y;
    }

    y.pere = x;
  }

/**
 * Corrige les métadonnées après une rotation droite dans un arbre rouge-noir.
 * <p>
 * Cette méthode ajuste les compteurs associés aux nœuds (par exemple, {@code numGauche} et {@code numDroit}) 
 * après une rotation droite pour maintenir la cohérence des données dans la nouvelle structure de l'arbre.
 * Les corrections prennent en compte plusieurs configurations des sous-arbres gauche et droit.
 * </p>
 * 
 * <p>
 * Les cas principaux pris en charge :
 * </p>
 * <ul>
 *   <li>Cas 1 : Seuls le nœud droit de y et le nœud droit de y.gauche sont des sentinelles.</li>
 *   <li>Cas 2 : Le nœud droit de y est une sentinelle, mais le nœud droit de y.gauche existe.</li>
 *   <li>Cas 3 : Le nœud droit de y existe, mais le nœud droit de y.gauche est une sentinelle.</li>
 *   <li>Cas 4 : Les nœuds droit de y et de y.gauche existent tous les deux.</li>
 * </ul>
 * 
 * <p>
 * Cette méthode est appelée automatiquement par {@code rotationDroite()} pour garantir 
 * l'intégrité des informations associées aux nœuds après une rotation.
 * </p>
 * 
 * @param y le nœud pivot de la rotation droite
 */
  private void rotationDroiteCorrection(Noeud y) {
    // Cas 1 : Seuls y, y.gauche et y.gauche.gauche existent.
    if (y.droit == sentinelle && y.gauche.droit == sentinelle) {
      y.numDroit = 0;
      y.numGauche = 0;
      y.gauche.numDroit = 1;
    }

    // Cas 2 : y.gauche.drooit existe également en plus du cas 1
    else if (y.droit == sentinelle && y.gauche.droit != sentinelle) {
      y.numDroit = 0;
      y.numGauche = 1 + y.gauche.droit.numDroit + y.gauche.droit.numGauche;
      y.gauche.numDroit = 2 + y.gauche.droit.numDroit + y.gauche.droit.numGauche;
    }

    // Cas 3 : y.droit existe également en plus du cas 1
    else if (y.droit != sentinelle && y.gauche != sentinelle && y.gauche.droit == sentinelle) {
      y.numGauche = 0;
      y.gauche.numDroit = 2 + y.droit.numDroit + y.droit.numGauche;

    }

    // Cas 4 : y.droit & y.gauche.droit existent en plus du cas 1
    else if (y.gauche != sentinelle && y.gauche.droit != sentinelle) {
      y.numGauche = 1 + y.gauche.droit.numDroit + y.gauche.droit.numGauche;
      y.gauche.numDroit = 3 + y.droit.numDroit + y.droit.numGauche + y.gauche.droit.numDroit
          + y.gauche.droit.numGauche;
    }

  }

  // Quelques méthodes utiles

  /**
   * Recherche une clé. Cette méthode peut être utilisée par
   * {@link #contains(Object)} et {@link #remove(Object)}
   * 
   * @param o la clé à chercher
   * @return le noeud qui contient la clé ou null si la clé n'est pas trouvée.
   */
  private Noeud rechercher(Object o) {
    return rechercher(racine, o);
  }

  private Noeud rechercher(Noeud racine, Object o) {
    if (racine == sentinelle || racine.cle == o)
      return racine;
    if (cmp.compare((E) o, racine.cle) < 0) {
      return rechercher(racine.gauche, o);
    } else {
      return rechercher(racine.droit, o);
    }
  }

  /**
   * Supprime le noeud z. Cette méthode peut être utilisée dans
   * {@link #remove(Object)} et {@link Iterator#remove()}
   * 
   * @param z le noeud à supprimer
   * @return le noeud contenant la clé qui suit celle de z dans l'ordre des clés.
   *         Cette valeur de retour peut être utile dans {@link Iterator#remove()}
   */
  private Noeud supprimer(Noeud z) {
    Noeud y, x = sentinelle;
    couleur couleurOriginale;
    
    if (z.gauche == sentinelle || z.droit == sentinelle)
      y = z;
    else
      y = z.suivant();
    
    couleurOriginale = y.couleur;

    if (y.gauche != sentinelle)
      x = y.gauche;
    else
      x = y.droit;
    
    x.pere = y.pere;

    if (y.pere == sentinelle) {
      racine = x;
    } else {
      if (y == y.pere.gauche)
        y.pere.gauche = x;
      else
        y.pere.droit = x;
    }

    if (y != z)
      z.cle = y.cle;
    
    if (couleurOriginale == couleur.N) {
      supprimerCorrection(x);
    }
    
    return x;
  }

  /**
   * Correction apres suppression d'un noeud noir
   * 
   * @param x le noeud a partir duquel on effectue la correction
   */
  private void supprimerCorrection(Noeud x) {
    Noeud w;
    while (x != racine && x.couleur == couleur.N) {
      if (x == x.pere.gauche) {
        w = x.pere.droit;
        
        if (w.couleur == couleur.R) {
          w.couleur = couleur.N;
          x.pere.couleur = couleur.R;
          rotationGauche(x.pere);
          w = x.pere.droit;
        }
        
        if (w.gauche.couleur == couleur.N && w.droit.couleur == couleur.N) {
          w.couleur = couleur.R;
          x = x.pere;
        } else {
          if (w.droit.couleur == couleur.N) {
            w.gauche.couleur = couleur.N;
            w.couleur = couleur.R;
            rotationDroite(w);
            w = x.pere.droit;
          }
          
          w.couleur = x.pere.couleur;
          x.pere.couleur = couleur.N;
          w.droit.couleur = couleur.N;
          rotationGauche(x.pere);
          x = racine;
        }
      } else {
        w = x.pere.gauche;
        
        if (w.couleur == couleur.R) {
          w.couleur = couleur.N;
          x.pere.couleur = couleur.R;
          rotationDroite(x.pere);
          w = x.pere.gauche;
        }
        
        if (w.droit.couleur == couleur.N && w.gauche.couleur == couleur.N) {
          w.couleur = couleur.R;
          x = x.pere;
        } else {
          if (w.gauche.couleur == couleur.N) {
            w.droit.couleur = couleur.N;
            w.couleur = couleur.R;
            rotationGauche(w);
            w = x.pere.gauche;
          }
          
          w.couleur = x.pere.couleur;
          x.pere.couleur = couleur.N;
          w.gauche.couleur = couleur.N;
          rotationDroite(x.pere);
          x = racine;
        }
      }
    }
    x.couleur = couleur.N;
  }

  /**
   * Les itérateurs doivent parcourir les éléments dans l'ordre ! Ceci peut se
   * faire facilement en utilisant {@link Noeud#minimum()} et
   * {@link Noeud#suivant()}
   */
  private class ARNIterator implements Iterator<E> {
    private Noeud noeudSuivant;
    private Noeud courant;

    public ARNIterator() {
      noeudSuivant = racine != sentinelle ? racine.minimum() : sentinelle;
      courant = sentinelle;
    }

    public boolean hasNext() {
      return noeudSuivant != sentinelle;
    }

    public E next() {
      if (!hasNext()) {
        throw new NoSuchElementException();
      }

      courant = noeudSuivant;
      noeudSuivant = noeudSuivant.suivant();

      return courant.cle;
    }

    public void remove() {
      if (courant == sentinelle)
        throw new IllegalStateException();

      supprimer(courant);
      taille--;
      courant = sentinelle;
    }
  }

  // Pour un "joli" affichage

  @Override
  public String toString() {
    StringBuffer buf = new StringBuffer();
    toString(racine, buf, "", maxStrLen(racine));
    return buf.toString();
  }

  private void toString(Noeud x, StringBuffer buf, String path, int len) {
    if (x == sentinelle)
      return;
    toString(x.droit, buf, path + "D", len);
    for (int i = 0; i < path.length(); i++) {
      for (int j = 0; j < len + 6; j++)
        buf.append(' ');
      char c = ' ';
      if (i == path.length() - 1)
        c = '+';
      else if (path.charAt(i) != path.charAt(i + 1))
        c = '|';
      buf.append(c);
    }
    buf.append("--- " + x.cle.toString() + ":" + x.couleur);
    if (x.gauche != sentinelle || x.droit != sentinelle) {
      buf.append(" ---");
      for (int j = x.cle.toString().length(); j < len; j++)
        buf.append('-');
      buf.append('|');
    }
    buf.append("\n");
    toString(x.gauche, buf, path + "G", len);
  }

  private int maxStrLen(Noeud x) {
    return x == sentinelle ? 0 : Math.max(x.cle.toString().length(),
        Math.max(maxStrLen(x.gauche), maxStrLen(x.droit)));
  }

  @Override
  public boolean remove(Object o) {
    if (o == null) {
      return false;
    }
    
    if (!contains(o)) {
      return false;
    }
    
    Noeud noeud = rechercher(o);
    supprimer(noeud);
    taille--;
    return true;
  }

  @Override
  public boolean contains(Object o) {
    if (o == null) {
      return false;
    }
    return (rechercher(o) != sentinelle);
  }

  @Override
  public boolean isEmpty() {
    return size() == 0;
  }
  
  @Override
  public void clear() {
      racine = sentinelle;
      taille = 0;
  }
  
  @Override
  public boolean removeAll(Collection<?> c) {
      boolean modified = false;
      for (Object element : c) {
          if (remove(element)) {
              modified = true;
          }
      }
      return modified;
  }
}