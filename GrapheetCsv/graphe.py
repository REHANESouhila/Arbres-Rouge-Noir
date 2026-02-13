import matplotlib.pyplot as plt
import pandas as pd
import numpy as np

# Liste des fichiers CSV
files = [
    "etudeInsertionAleatoire.csv",
    "etudeInsertionCroissante.csv",
    "etudeRechercheAleatoire_Absent.csv",
    "etudeRechercheAleatoire_Present.csv",
    "etudeRechercheCroissante_Absent.csv",
    "etudeRechercheCroissante_Present.csv"
]

# Titres des graphes
titles = [
    "Insertion aléatoire",
    "Insertion croissante",
    "Recherche aléatoire (absent)",
    "Recherche aléatoire (présent)",
    "Recherche croissante (absent)",
    "Recherche croissante (présent)"
]

def draw_graph(csv_file, title, output_file):
    try:
        # Lecture du CSV
        data = pd.read_csv(csv_file, sep=';')

        # Tailles (colonnes sauf la première)
        tailles = [int(col) for col in data.columns[1:]]

        # Identifier les lignes ARN et ABR
        arn_row = data[data.iloc[:, 0].str.contains("ARN")]
        abr_row = data[data.iloc[:, 0].str.contains("ABR")]

        arn_temps = arn_row.iloc[0, 1:].astype(float).values
        abr_temps = abr_row.iloc[0, 1:].astype(float).values

        # Remplacer les 0 par NaN pour l'échelle log
        arn_temps = np.where(arn_temps == 0, np.nan, arn_temps)
        abr_temps = np.where(abr_temps == 0, np.nan, abr_temps)

        # Création du graphe
        plt.figure(figsize=(8, 5))
        plt.plot(tailles, arn_temps, label="ARN", linewidth=2)
        plt.plot(tailles, abr_temps, label="ABR", linewidth=2)

        plt.xlabel("Taille n")
        plt.ylabel("Temps (s)")
        plt.title(title)
        plt.legend()
        plt.grid(True, linestyle="--", alpha=0.6)

        plt.xscale("log")
        plt.yscale("log")

        plt.tight_layout()
        plt.savefig(output_file, dpi=300)
        plt.close()

        print(f"Graphique sauvegardé : {output_file}")

    except Exception as e:
        print(f"Erreur avec {csv_file} : {e}")

# Génération des graphes
for i, file in enumerate(files):
    draw_graph(file, titles[i], f"graph_{i+1}.png")
