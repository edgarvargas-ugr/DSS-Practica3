package es.ugr.dss.dssshop.model;

import com.google.gson.annotations.SerializedName;

public class Product {
    private Long id;

    @SerializedName("nombre")
    private String name;

    @SerializedName("precio")
    private Double price;

    public Long getId() { return id; }
    public String getName() { return name; }
    public Double getPrice() { return price == null ? 0.0 : price; }


}
