package interceptor;

import model.HttpRequest;
import model.HttpResponse;

import java.util.List;

public class InterceptorChain {
    private final List<Interceptor> interceptors;
    private int currentIndex = 0;

    public InterceptorChain(List<Interceptor> interceptors) {
        this.interceptors = interceptors;
    }

    public void intercept(HttpRequest request, HttpResponse response) {
        if (currentIndex < interceptors.size()) {
            var currentInterceptor = interceptors.get(currentIndex);
            currentIndex++;
            currentInterceptor.intercept(request, response, this);
        }
    }
}