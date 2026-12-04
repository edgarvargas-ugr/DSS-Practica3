package es.ugr.dss.dssshop.model;

import com.google.gson.annotations.SerializedName;

public class Product {
    private Long id;

    @SerializedName("nombre")
    private String name;

    @SerializedName("precio")
    private Double price;

    @SerializedName("urlImagenProducto")
    private String imageUrl;

    public Product(String name, Double price, String imageUrl){
        this.name = name;
        this.price = price;
        this.imageUrl =imageUrl;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Double getPrice() { return price == null ? 0.0 : price; }

    public String getImageUrl() { return imageUrl; }
}
