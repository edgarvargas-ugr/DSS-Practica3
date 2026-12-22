package es.ugr.dss.dssshop.api;

import java.util.List;

import es.ugr.dss.dssshop.model.Store;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface StoreApi {
    @GET("api/tiendas")
    Call<List<Store>> getStores();

    @POST("api/tiendas")
    Call<Store> createStore(@Header("Authorization") String auth, @Body Store store);

    @PUT("api/tiendas/{id}")
    Call<Store> updateStore(@Header("Authorization") String auth,
                            @Path("id") long id, @Body Store store);

    @DELETE("api/tiendas/{id}")
    Call<Void> deleteStore(@Header("Authorization") String auth, @Path("id") long id);
}
