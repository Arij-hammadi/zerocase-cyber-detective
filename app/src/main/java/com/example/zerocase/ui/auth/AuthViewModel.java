package com.example.zerocase.ui.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.zerocase.data.repository.AuthRepository;
import com.example.zerocase.data.repository.RepoCallback;

/** State + logic of the login/register screen. Survives screen rotation. */
public class AuthViewModel extends ViewModel {

    private final AuthRepository repository = AuthRepository.getInstance();

    private final MutableLiveData<Boolean> registerMode = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> authenticated = new MutableLiveData<>(false);

    // Read-only views for the Activity
    public LiveData<Boolean> isRegisterMode() { return registerMode; }
    public LiveData<Boolean> isLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<Boolean> isAuthenticated() { return authenticated; }

    public void toggleMode() {
        registerMode.setValue(!isRegister());
        error.setValue(null);
    }

    public void submit(String email, String password, String confirm) {
        if (Boolean.TRUE.equals(loading.getValue())) return;   // ignore double taps

        String problem = AuthValidator.validate(email, password, confirm, isRegister());
        if (problem != null) {
            error.setValue(problem);
            return;
        }

        loading.setValue(true);
        error.setValue(null);
        RepoCallback<Void> callback = new RepoCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                loading.setValue(false);
                authenticated.setValue(true);
            }

            @Override
            public void onError(String message) {
                loading.setValue(false);
                error.setValue(message);
            }
        };

        String cleanEmail = email.trim();
        if (isRegister()) {
            repository.register(cleanEmail, password, callback);
        } else {
            repository.signIn(cleanEmail, password, callback);
        }
    }

    private boolean isRegister() {
        return Boolean.TRUE.equals(registerMode.getValue());
    }
}