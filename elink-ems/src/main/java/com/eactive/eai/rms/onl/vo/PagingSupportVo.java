package com.eactive.eai.rms.onl.vo;

public interface PagingSupportVo {

    public int getStartNum();

    public int getEndNum();

    public int getTotalCount();

    public void setTotalCount(int totalCount);

    public int getDisplayCount();

    public void setDisplayCount(int pagingSize);

    public int getCurrentPageNum();

    public void setCurrentPageNum(int currentPage);
}
