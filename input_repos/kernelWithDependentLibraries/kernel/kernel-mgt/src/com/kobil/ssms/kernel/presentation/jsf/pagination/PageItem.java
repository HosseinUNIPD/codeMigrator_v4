package com.kobil.ssms.kernel.presentation.jsf.pagination;

public class PageItem {
    private int pageNumber;
    private boolean isSelected;

    public PageItem(int pageIndex, boolean isSelected) {
        this.pageNumber = pageIndex;
        this.isSelected = isSelected;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public void setPageNumber(int pageNumber) {
        this.pageNumber = pageNumber;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }
}
