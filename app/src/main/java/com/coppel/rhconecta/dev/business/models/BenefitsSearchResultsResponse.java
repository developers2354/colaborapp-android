package com.coppel.rhconecta.dev.business.models;

import java.util.List;

public class BenefitsSearchResultsResponse extends BenefitsSearchResponse<BenefitsSearchResultsResponse.Response> {

    public class Response {

        private List<BenefitsCategoriesResponse.CategoryResult> Categorias;

        public List<BenefitsCategoriesResponse.CategoryResult> getCategorias() {
            return Categorias;
        }

        public void setCategorias(List<BenefitsCategoriesResponse.CategoryResult> categorias) {
            Categorias = categorias;
        }
    }
}
