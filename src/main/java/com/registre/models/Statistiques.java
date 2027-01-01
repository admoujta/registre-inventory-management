package com.registre.models;

import java.math.BigDecimal;

public record Statistiques(long produits, long categories, long fournisseurs,
                           long mouvements, long quantite, long faibles,
                           long ruptures, BigDecimal valeur) {
}
