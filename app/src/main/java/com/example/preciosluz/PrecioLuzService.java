
package com.example.preciosluz;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface PrecioLuzService {

    @GET("indicators/1001")
    Call<PrecioLuzResponse> getPrecios(
            @Query("start_date") String fechaInicio,
            @Query("end_date") String fechaFin,
            @Query("geo_ids[]") int geoId
    );
}
