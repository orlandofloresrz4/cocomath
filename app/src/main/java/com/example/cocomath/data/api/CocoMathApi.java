package com.example.cocomath.data.api;

import com.example.cocomath.data.model.EjercicioResponse;
import com.example.cocomath.data.model.EvaluarRequest;
import com.example.cocomath.data.model.EvaluarResponse;
import com.example.cocomath.data.model.PerfilResponse;
import com.example.cocomath.data.model.RecomendarRequest;
import com.example.cocomath.data.model.RegistrarRespuestaRequest;
import com.example.cocomath.data.model.RegistrarRespuestaResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface CocoMathApi {

    @GET("/")
    Call<String> root();

    @POST("/recomendar")
    Call<List<EjercicioResponse>> recomendar(@Body RecomendarRequest request);

    @POST("/registrar-respuesta")
    Call<RegistrarRespuestaResponse> registrarRespuesta(@Body RegistrarRespuestaRequest request);

    @POST("/evaluar")
    Call<EvaluarResponse> evaluar(@Body EvaluarRequest request);

    @GET("/perfil/{student_id}")
    Call<PerfilResponse> obtenerPerfil(@Path("student_id") int studentId);

    @GET("/ejercicios")
    Call<List<EjercicioResponse>> obtenerEjercicios(@Query("nivel") Integer nivel, @Query("tipo") String tipo);
}
