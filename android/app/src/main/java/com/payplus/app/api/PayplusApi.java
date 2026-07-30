package com.payplus.app.api;

import com.payplus.app.api.model.Account;
import com.payplus.app.api.model.AuthResponse;
import com.payplus.app.api.model.IngestResult;
import com.payplus.app.api.model.LoginRequest;
import com.payplus.app.api.model.MeshAvailabilityResponse;
import com.payplus.app.api.model.MeshPacket;
import com.payplus.app.api.model.ServerKeyResponse;
import com.payplus.app.api.model.Transaction;
import com.payplus.app.api.model.WalletLoadRequest;
import com.payplus.app.api.model.WalletPayRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface PayplusApi {

    @POST("api/auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    @GET("api/mesh/availability")
    Call<MeshAvailabilityResponse> meshAvailability(@Query("nearbyDevices") int nearbyDevices);

    @GET("api/accounts")
    Call<List<Account>> getAccounts();

    @GET("api/transactions")
    Call<List<Transaction>> getTransactions();

    @POST("api/wallet/load")
    Call<Account> loadWallet(@Body WalletLoadRequest request);

    @POST("api/wallet/pay")
    Call<Transaction> payFromWallet(@Body WalletPayRequest request);

    @GET("api/wallet/sync/{vpa}")
    Call<Object> syncWallet(@Path("vpa") String vpa);

    @GET("api/auth/me")
    Call<Object> me(@Header("Authorization") String bearerToken);

    @GET("api/server-key")
    Call<ServerKeyResponse> getServerKey();

    @POST("api/bridge/ingest")
    Call<IngestResult> bridgeIngest(
            @Body MeshPacket packet,
            @Header("X-Bridge-Node-Id") String bridgeNodeId,
            @Header("X-Hop-Count") int hopCount);
}
