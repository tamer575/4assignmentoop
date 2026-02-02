package com.ttta.entity;

public class Category {
    private final Integer id;
    private final String name;

    /**
     * @param id database id
     * @param name category name
     */
    public Category(Integer id, String name) {
        this.id = id;
        this.name = name;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
