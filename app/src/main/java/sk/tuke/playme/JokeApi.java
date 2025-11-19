package sk.tuke.playme;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface JokeApi {
    @GET("joke/Any")
    Call<JokeResponse> getJoke(@Query("type") String type);
}