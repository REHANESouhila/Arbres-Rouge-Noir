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
public class ABR<E> extends AbstractCollection<E> {
  private Noeud racine;
  private int taille;
  private Comparator<? super E> cmp;

  private class Noeud {
    E cle;
    Noeud gauche;
    Noeud droit;
    Noeud pere;

    Noeud(E cle) {
      this.cle = cle;
    }

    /**
     * Renvoie le noeud contenant la clé minimale du sous-arbre enraciné dans ce
     * noeud
     * 
     * @return le noeud contenant la clé minimale du sous-arbre enraciné dans ce
     *         noeud
     */
    Noeud minimum() {
      Noeud current = this;
      while (current.gauche != null) {
        current = current.gauche;
      }
      return current;
    }

    /**
     * Renvoie le successeur de ce noeud
     * 
     * @return le noeud contenant la clé qui suit la clé de ce noeud dans l'ordre
     *         des clés, null si c'es le noeud contenant la plus grande clé
     */
    Noeud suivant() {
      if (this.droit != null) {
        return this.droit.minimum();
      }
      Noeud current = this;
      Noeud parent = current.pere;
      while (parent != null && current == parent.droit) {
        current = parent;
        parent = parent.pere;
      }

      return parent;
    }
  }

  // Consructeurs

  /**
   * Crée un arbre vide. Les éléments sont ordonnés selon l'ordre naturel
   */
  public ABR() {
    this.taille = 0;
    this.racine = null;
    this.cmp = null;
  }

  /**
   * Crée un arbre vide. Les éléments sont comparés selon l'ordre imposé par le
   * comparateur
   * 
   * @param cmp le comparateur utilisé pour définir l'ordre des éléments
   */
  public ABR(Comparator<? super E> cmp) {
    this.cmp = cmp;
    this.racine = null;
    this.taille = 0;
  }

  /**
   * Constructeur par recopie. Crée un arbre qui contient les mêmes éléments que
   * c. L'ordre des éléments est l'ordre naturel.
   * 
   * @param c la collection à copier
   */
  public ABR(Collection<? extends E> c) {
    this();
    addAll(c);
  }

  @Override
  public Iterator<E> iterator() {
    return new ABRIterator();
  }

  @Override
  public int size() {
    return taille;
  }

  // Méthode pour comparer deux éléments
  private int comparer(E a, E b) {
    if (cmp != null) {
      return cmp.compare(a, b);
    } else {
      try {
        return ((Comparable<? super E>) a).compareTo(b);
      } catch (ClassCastException e) {
        throw new IllegalArgumentException("Les éléments ne sont pas comparables", e);
      }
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
    if (o == null || (cmp == null && !(o instanceof Comparable))) {
      return null; // L'objet n'est pas comparable ou est null
    }

    try {
      E element = (E) o;
      Noeud current = racine;
      while (current != null) {
        int cmpResult = comparer(element, current.cle);
        if (cmpResult == 0) {
          return current;
        } else if (cmpResult < 0) {
          current = current.gauche;
        } else {
          current = current.droit;
        }
      }
    } catch (ClassCastException e) {
      return null; // L'objet n'est pas du bon type
    }

    return null;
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
    if (z == null)
      return null;

    Noeud y;

    if (z.gauche == null || z.droit == null) { // Cas : 0 ou 1 enfant
      y = (z.gauche != null) ? z.gauche : z.droit;
      remplacer(z, y);
      taille--;
    } else { // Cas : 2 enfants
      y = z.droit.minimum(); // Trouver le successeur
      z.cle = y.cle; // Copier la clé du successeur
      supprimer(y); // Supprimer le successeur
    }

    return y;
  }

  private void remplacer(Noeud u, Noeud v) {
    if (u.pere == null) {
      racine = v; // u était la racine, maintenant v devient la racine
    } else if (u == u.pere.gauche) {
      u.pere.gauche = v;
    } else {
      u.pere.droit = v;
    }

    if (v != null) {
      v.pere = u.pere; // MAJ de la reference parent de v
    }
  }

  /**
   * Les itérateurs doivent parcourir les éléments dans l'ordre ! Ceci peut se
   * faire facilement en utilisant {@link Noeud#minimum()} et
   * {@link Noeud#suivant()}
   */
  private class ABRIterator implements Iterator<E> {
    private Noeud current; // Le nœud actuel lors de l'itération
    private Noeud lastReturned; // Dernier nœud retourné par next()

    ABRIterator() {
      current = (racine == null) ? null : racine.minimum();
      lastReturned = null;
    }

    @Override
    public boolean hasNext() {
      return current != null;
    }

    @Override
    public E next() {
      if (current == null) {
        throw new NoSuchElementException();
      }
      lastReturned = current; // Stocke le nœud actuel pour suppression ultérieure
      E value = current.cle; // Sauvegarde la clé actuelle
      current = current.suivant(); // Passe au nœud suivant (successeur in-order)
      return value;
    }

    @Override
    public void remove() {
      if (lastReturned == null) {
        throw new IllegalStateException("next() doit être appelée avant remove()");
      }

      Noeud parentOfDeleted = supprimer(lastReturned);
      if (parentOfDeleted == current) {
        current = parentOfDeleted.suivant();
      }
      lastReturned = null;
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
    if (x == null)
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
    buf.append("-- " + x.cle.toString());
    if (x.gauche != null || x.droit != null) {
      buf.append(" --");
      for (int j = x.cle.toString().length(); j < len; j++)
        buf.append('-');
      buf.append('|');
    }
    buf.append("\n");
    toString(x.gauche, buf, path + "G", len);
  }

  private int maxStrLen(Noeud x) {
    return x == null ? 0 : Math.max(x.cle.toString().length(), Math.max(maxStrLen(x.gauche), maxStrLen(x.droit)));
  }

  // Les autres méthodes à surcharger.
  public boolean add(E element) {
    if (element == null) {
      throw new IllegalArgumentException("Les valeurs nulles ne sont pas autorisées");
    }

    if (racine == null) {
      racine = new Noeud(element);
      taille++;
      return true;
    } else {
      return inserer(racine, element);
    }
  }

  /**
   * Insère un élément
   * 
   * @param node
   * @param element
   * @return
   */
  private boolean inserer(Noeud node, E element) {
    Noeud current = node;
    Noeud parent = null;

    while (current != null) {
      parent = current;
      int cmpResult = comparer(element, current.cle);

      if (cmpResult == 0) {
        return false; // L'élément est déjà présent
      } else if (cmpResult < 0) {
        current = current.gauche;
      } else {
        current = current.droit;
      }
    }

    // Nous avons trouvé la position où insérer le nouvel élément
    Noeud newNode = new Noeud(element);
    if (parent == null) {
      racine = newNode; // L'arbre était vide
    } else if (comparer(element, parent.cle) < 0) {
      parent.gauche = newNode;
    } else {
      parent.droit = newNode;
    }

    newNode.pere = parent;
    taille++;
    return true;
  }

  @Override
  public boolean contains(Object o) {
    return rechercher(o) != null;
  }
}