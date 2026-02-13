package arn;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class ARNTest {
  @Test
  public void testARNVide() {
    ARN arn = new ARN();
    
    String resultatAttendu = "";
    String resultatEffectif = arn.toString();
    
    assertEquals(resultatAttendu, resultatEffectif, "Création arn vide.");
  }
  
  @Test
  public void testInsertionNoeudNull() {
    ARN arn = new ARN();
    
    arn.add(null);
    
    String resultatAttendu = "";
    String resultatEffectif = arn.toString();
    
    assertEquals(resultatAttendu, resultatEffectif, "Insertion d'un noeud null");
  }
  
  @Test
  public void testInsertionEtRacineNoir() {
    ARN arn = new ARN();
    
    arn.add(5);
    
    String resultatAttendu = "--- 5:N\n";
    String resultatEffectif = arn.toString();
    
    assertEquals(resultatAttendu, resultatEffectif, "Insertion d'un premier noeud (racine), vérification qu'elle est noire.");
  }
  
  @Test
  public void testInsertionDoublon1() {
    ARN arn = new ARN();
    
    arn.add(5);
    arn.add(5);
    
    String resultatAttendu = "       +--- 5:R\n"
                            + "--- 5:N ---|\n";
    String resultatEffectif = arn.toString();
    
    assertEquals(resultatAttendu, resultatEffectif, "Insertion d'un doublon (1).");
  }
  
  @Test
  public void testInsertionDoublon2() {
    ARN arn = new ARN();
    
    arn.add(5);
    arn.add(6);
    arn.add(5);
    
    String resultatAttendu = "       +--- 6:R\n"
                            + "--- 5:N ---|\n"
                            + "       +--- 5:R\n";
    String resultatEffectif = arn.toString();
    
    assertEquals(resultatAttendu, resultatEffectif, "Insertion d'un doublon (2).");
  }
  
  @Test
  public void testInsertionDoublon3() {
    ARN arn = new ARN();
    
    arn.add(5);
    arn.add(4);
    arn.add(6);
    arn.add(5);
    
    String resultatAttendu = "       +--- 6:N ---|\n"
                            + "       |       +--- 5:R\n"
                            + "--- 5:N ---|\n"
                            + "       +--- 4:N\n";
    String resultatEffectif = arn.toString();
    
    assertEquals(resultatAttendu, resultatEffectif, "Insertion d'un doublon (3).");
  }
  
  @Test
  public void testRecherche1() {
    ARN arn = new ARN();
    
    arn.add(5);
    
    boolean resultatAttendu = false;
    boolean resultatEffectif = arn.contains(0);
    
    assertEquals(resultatAttendu, resultatEffectif, "Recherche (1) dans l'arn d'un noeud non présent.");
  }
  
  @Test
  public void testRecherche2() {
    ARN arn = new ARN();
    
    arn.add(5);
    
    boolean resultatAttendu = false;
    boolean resultatEffectif = arn.contains(null);
    
    assertEquals(resultatAttendu, resultatEffectif, "Recherche (2) dans l'arn d'un noeud null.");
  }
  
  @Test
  public void testRecherche3() {
    ARN arn = new ARN();
    
    arn.add(5);
    
    boolean resultatAttendu = true;
    boolean resultatEffectif = arn.contains(5);
    
    assertEquals(resultatAttendu, resultatEffectif, "Recherche (3) dans l'arn d'un noeud présent.");
  }
  
  @Test
  public void testSuppression1() {
    ARN arn = new ARN();
    
    arn.add(5);
    arn.add(4);
    arn.add(6);
    
    boolean resultatAttendu = false;
    boolean resultatEffectif = arn.remove(null);
    
    assertEquals(resultatAttendu, resultatEffectif, "Suppression (1) d'un noeud null.");
  }
  
  @Test
  public void testSuppression2() {
    ARN arn = new ARN();
    
    arn.add(5);
    arn.add(4);
    arn.add(6);
    
    boolean resultatAttendu = false;
    boolean resultatEffectif = arn.remove(0);
    
    assertEquals(resultatAttendu, resultatEffectif, "Suppression (2) d'un noeud non présent dans l'arn.");
  }
  
  @Test
  public void testSuppression3() {
    ARN arn = new ARN();
    
    arn.add(5);
    arn.add(4);
    arn.add(6);
    
    arn.remove(4);
    
    String resultatAttendu = "       +--- 6:R\n"
                              + "--- 5:N ---|\n";
    String resultatEffectif = arn.toString();
    
    assertEquals(resultatAttendu, resultatEffectif, "Suppression (3) d'un noeud sans enfants.");
  }
  
  @Test
  public void testSuppression4() {
    ARN arn = new ARN();
    
    arn.add(5);
    arn.add(4);
    arn.add(6);
    arn.add(1);
    arn.add(2);
    arn.add(3);
    arn.add(7);
    arn.add(8);
    arn.add(9);
    
    arn.remove(7);
    
    String resultatAttendu = "               +--- 9:R\n"
                          + "       +--- 8:R ---|\n"
                          + "       |       +--- 6:N\n"
                          + "--- 5:N ---|\n"
                          + "       |       +--- 4:N ---|\n"
                          + "       |       |       +--- 3:R\n"
                          + "       +--- 2:R ---|\n"
                          + "               +--- 1:N\n";
    String resultatEffectif = arn.toString();
    
    assertEquals(resultatAttendu, resultatEffectif, "Suppression (4) d'un noeud + correction.");
  }
}
