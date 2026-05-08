package com.example.knowzy_domain_based.ui.processing;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.knowzy_domain_based.data.model.DecisionResponse;
import com.example.knowzy_domain_based.domain.usecase.AnalyzeUseCase;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProcessingViewModel extends ViewModel {

    private final MutableLiveData<Boolean> loading = new MutableLiveData<>();
    private final MutableLiveData<DecisionResponse> result = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();

    private final AnalyzeUseCase useCase = new AnalyzeUseCase();

    private boolean isRequestRunning = false;

    public LiveData<Boolean> isLoading() {
        return loading;
    }

    public LiveData<DecisionResponse> getResult() {
        return result;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void analyze(String input) {

        if (isRequestRunning) return;

        isRequestRunning = true;
        loading.setValue(true);

        useCase.execute(input).enqueue(new Callback<DecisionResponse>() {

            @Override
            public void onResponse(Call<DecisionResponse> call, Response<DecisionResponse> response) {

                isRequestRunning = false;
                loading.setValue(false);

                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(response.body());
                } else {
                    error.setValue("Server error");
                }
            }

            @Override
            public void onFailure(Call<DecisionResponse> call, Throwable t) {

                isRequestRunning = false;
                loading.setValue(false);
                error.setValue("Network error");
            }
        });
    }
}