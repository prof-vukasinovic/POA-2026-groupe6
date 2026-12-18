package main.persistence;

import java.util.List;

import main.model.Niveau;

/* Source des niveaux.
 */
public interface DepotNiveaux {
    List<Niveau> chargerTous() throws FormatNiveauException;
}