package com.coppel.rhconecta.dev.business.models;

import java.util.List;

public class BenefitsSearchEmptyResponse extends BenefitsSearchResponse<BenefitsSearchEmptyResponse.Response> {

    public class Response {

        private String menssage;

        private List<BenefitsCategoriesResponse.CategoryEmpty> Categorias;

        public List<BenefitsCategoriesResponse.CategoryEmpty> getCategorias() {
            return Categorias;
        }

        public void setCategorias(List<BenefitsCategoriesResponse.CategoryEmpty> categorias) {
            Categorias = categorias;
        }
    }
}
