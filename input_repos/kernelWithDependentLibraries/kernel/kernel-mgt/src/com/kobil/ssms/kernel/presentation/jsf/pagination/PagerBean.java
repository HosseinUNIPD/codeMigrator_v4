package com.kobil.ssms.kernel.presentation.jsf.pagination;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.google.common.collect.Iterables;
import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.presentation.jsf.DataControlBean;

@Named("pagerBean")
@SessionScoped
public class PagerBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private int pagerSize;
    private int currentPageNumber;
    private boolean actionNextEnabled;
    private boolean actionNextGroupEnabled;
    private RangeParams rangeParams;
    private List<PageItem> data;
    private boolean paging = false;
    private ComponentReference<UIXComponent> pagerData;
    private DataControlBean bean;

    @Inject
    private UserSession userSession;

    public int getPageSize() {
        return userSession.getRowsPerPage();
    }

    public int getCurrentPageNumber() {
        return currentPageNumber;
    }

    public void setCurrentPageNumber(int currentPageNumber) {
        this.currentPageNumber = currentPageNumber;
    }

    public boolean isActionNextEnabled() {
        return actionNextEnabled;
    }

    public List<PageItem> getData() {
        return data;
    }

    public boolean isActionNextGroupEnabled() {
        return actionNextGroupEnabled;
    }

    public int getPagerSize() {
        return pagerSize;
    }

    public void setPagerSize(int pagerSize) {
        this.pagerSize = pagerSize;
    }

	public UIXComponent getPagerData() {
		return pagerData == null ? null : pagerData.getComponent();
	}

	public void setPagerData(UIXComponent pagerData) {
		this.pagerData = ComponentReference.newUIComponentReference(pagerData);
	}

    public RangeParams getRangeParams() {
        if (paging) {
            paging = false;
            return rangeParams;
        } else {
            currentPageNumber = 1;
            return new RangeParams(0, getPageSize() * pagerSize);
        }
    }

    public void setRangeParams(RangeParams rangeParams) {
        this.rangeParams = rangeParams;
    }

    public boolean isPaging() {
        return paging;
    }

    public void setPaging(boolean paging) {
        this.paging = paging;
    }

    @PostConstruct
    public void init() {
        pagerSize = Constants.AMOUNT_OF_PAGE_FOR_GETTING_FROM_DB;
        initializePageItems();
    }

    private void initializePageItems() {
        data = new ArrayList<>();
        actionNextEnabled = false;
        actionNextGroupEnabled = false;
        currentPageNumber = 1;
        paging = false;
        rangeParams = new RangeParams((currentPageNumber - 1) * getPageSize(), getPageSize() * pagerSize);
    }

    public void setBeanClass(DataControlBean bean) {
        this.bean = bean;
    }

    public void reload() {
        this.bean.reload();
    }

    public void changeRowsPerPage (int rowsPerPage) {
        switch (rowsPerPage) {
            case 25:
                userSession.setRowsPerPage25();
                break;
            case 50:
                userSession.setRowsPerPage50();
                break;
            case 100:
                userSession.setRowsPerPage100();
                break;
            case 250:
                userSession.setRowsPerPage250();
                break;
            case 500:
                userSession.setRowsPerPage500();
                break;
        }

        reload();
    }

    public void setActivePage(int pageNumber) {
        paging = true;
        setSelectedEntity(pageNumber);
        rangeParams = null;
        reload();
    }

    public void showNextPage() {
        paging = true;
        int currentPagerLastPage = Iterables.getLast(getData()).getPageNumber();
        setCurrentPageNumber(currentPageNumber + 1);
        if (currentPageNumber > currentPagerLastPage) {
            rangeParams = new RangeParams((currentPageNumber - 1) * getPageSize(), getPageSize() * pagerSize);
            data.clear();
        } else {
            rangeParams = null;
            setSelectedEntity(currentPageNumber);
        }
        reload();
    }

    public void showPreviousPage() {
        paging = true;
        int currentPagerFirstPage = Iterables.getFirst(getData(), null).getPageNumber();
        setCurrentPageNumber(currentPageNumber - 1);
        if (currentPageNumber < currentPagerFirstPage) {
            data.clear();
            rangeParams = new RangeParams((currentPageNumber - pagerSize) * getPageSize(), getPageSize() * pagerSize);
        } else {
            rangeParams = null;
            setSelectedEntity(currentPageNumber);
        }
        reload();
    }

    public void showNextGroup() {
        paging = true;
        int currentPagerLastPage = Iterables.getLast(getData()).getPageNumber();
        data.clear();
        setCurrentPageNumber(currentPagerLastPage + 1);
        rangeParams = new RangeParams((currentPageNumber - 1) * getPageSize(), getPageSize() * pagerSize);
        reload();
    }

    public void showPreviousGroup() {
        paging = true;
        int currentPagerFirstPage = Iterables.getFirst(getData(), null).getPageNumber();
        data.clear();
        setCurrentPageNumber(currentPagerFirstPage - getPagerSize());
        rangeParams = new RangeParams((currentPageNumber - 1) * getPageSize(), getPageSize() * pagerSize);
        reload();
    }

    private void setSelectedEntity(int pageNumber) {
        data.stream().forEach(x -> x.setSelected(false));

        PageItem selectedEntity = data.stream()
                .filter(x -> x.getPageNumber() == pageNumber)
                .findFirst()
                .orElse(null);

        if (selectedEntity != null) {
            selectedEntity.setSelected(true);
            currentPageNumber = pageNumber;
        }
        if (!actionNextGroupEnabled) {
            int lastPagerNumber = Iterables.getLast(data).getPageNumber();
            if (lastPagerNumber == currentPageNumber) {
                actionNextEnabled = false;
            } else {
                actionNextEnabled = true;
            }
        }
    }

    public void updatePageItems(int firstItemOnPage, int size, Boolean moreExist) {
        int start = firstItemOnPage / getPageSize() + 1;
        actionNextGroupEnabled = moreExist != null && moreExist;
        data.clear();
        actionNextEnabled = false;
        if (size > 0) {
            if (size > getPageSize()) {
                actionNextEnabled = true;
            }
            int lastPagerElement = start + pagerSize - 1;
            if (!actionNextGroupEnabled) {
                lastPagerElement = (size / getPageSize()) + start - 1;
                if (size % getPageSize() > 0) {
                    lastPagerElement++;
                }
            }
            for (int i = start; i <= lastPagerElement; i++) {
                data.add(new PageItem(i, i == currentPageNumber));
            }
        }
    }

    public SubListParams getSubListParams(int allDataSize) {
        int groupNumber = currentPageNumber / pagerSize;
        if (currentPageNumber % pagerSize == 0) {
            groupNumber--;
        }
        int from = (currentPageNumber - groupNumber * pagerSize - 1) * getPageSize();
        int to = from + getPageSize();
        if (to > allDataSize) {
            to = allDataSize;
        }
        return new SubListParams(from, to);
    }

    public void setSortingName(String sortBy) {
        this.bean.setSorting(sortBy);
        reload();
    }

    public boolean isDataExists() {
        return this.bean.isDataExists();
    }
}