package com.kobil.ssms.kernel.presentation.jsf;

import com.kobil.ssms.kernel.presentation.jsf.pagination.PagerBean;

import javax.inject.Inject;

public class DataControlBean {

     private boolean ascending = true;
     private String sortBy = null;

     public boolean isAscending() {
          return ascending;
     }

     public void setAscending(boolean ascending) {
          this.ascending = ascending;
     }

     public String getSortBy() {
          return sortBy;
     }

     public void setSortBy(String sortBy) {
          this.sortBy = sortBy;
     }

     public void setSorting(String sortBy) {
          if (this.sortBy.equals(sortBy)) {
               this.ascending = !this.ascending;
          } else {
               this.sortBy = sortBy;
          }
     }

     @Inject
     protected PagerBean pagerBean;

     public void reload() {
     }

     public boolean isDataExists() {
          return false;
     }

}
