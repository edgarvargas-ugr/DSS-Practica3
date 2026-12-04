package es.ugr.dss.dssshop.api;

import java.util.List;
import java.util.Map;

import es.ugr.dss.dssshop.model.Product;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ProductApi {
    @GET("api/product")
    Call<List<Product>> getProducts();

    @POST("api/orders")
    Call<Map<String, Object>> checkout(
            @Header("Authorization") String auth,
            @Body Map<String, Object> order);

    @POST("api/product")
    Call<Product> createProduct(@Header("Authorization") String auth, @Body Product product);

    @PUT("api/product/{id}")
    Call<Product> updateProduct(@Header("Authorization") String auth,
                                @Path("id") long id, @Body Product product);

    @DELETE("api/product/{id}")
    Call<Void> deleteProduct(@Header("Authorization") String auth, @Path("id") long id);

    @GET("admin/ping")
    Call<Void> ping(@Header("Authorization") String auth);

    @GET("api/product/busqueda")
    Call<List<Product>> searchProducts(
            @Query("nombre") String nombre,
            @Query("precioMenor") Double precioMenor,
            @Query("precioMayor") Double precioMayor);
}
