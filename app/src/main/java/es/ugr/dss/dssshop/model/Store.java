package es.ugr.dss.dssshop.model;

import com.google.gson.annotations.SerializedName;

public class Store {
    private Long id;

    @SerializedName("nombre")
    private String name;

    @SerializedName("direccion")
    private String address;

    @SerializedName("latitud")
    private Double latitude;

    @SerializedName("longitud")
    private Double longitude;

    public Store(String name, String address, Double latitude, Double longitude) {
        this.name = name;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address == null ? "" : address; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
}
