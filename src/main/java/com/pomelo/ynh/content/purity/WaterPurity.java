package com.pomelo.ynh.content.purity;

public enum WaterPurity {
    DIRTY(0, "dirty", 4, 2),
    PURIFIED(1, "purified", 7, 5);
    
    private final int id;
    private final String name;
    private final int thirstRestoration;
    private final int quenchedRestoration;
    
    WaterPurity(int id, String name, int thirstRestoration, int quenchedRestoration) {
        this.id = id;
        this.name = name;
        this.thirstRestoration = thirstRestoration;
        this.quenchedRestoration = quenchedRestoration;
    }
    
    public int getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public int getThirstRestoration() {
        return thirstRestoration;
    }
    
    public int getQuenchedRestoration() {
        return quenchedRestoration;
    }
    
    public static WaterPurity getById(int id) {
        for (WaterPurity purity : values()) {
            if (purity.id == id) {
                return purity;
            }
        }
        return DIRTY;
    }
    
    public static WaterPurity getByName(String name) {
        for (WaterPurity purity : values()) {
            if (purity.name.equals(name)) {
                return purity;
            }
        }
        return DIRTY;
    }
}