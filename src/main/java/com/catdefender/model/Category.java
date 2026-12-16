package com.catdefender.model;

public class Category {
    private int id;
    private String name;
    private String description;
    private int sortOrder;
    private boolean diamondOnly;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
    /** true: meo trong danh muc nay chi mua bang kim cuong. */
    public boolean isDiamondOnly() { return diamondOnly; }
    public void setDiamondOnly(boolean diamondOnly) { this.diamondOnly = diamondOnly; }
}
