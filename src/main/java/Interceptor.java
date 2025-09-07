
public interface Interceptor {
    void intercept(HttpRequest request, HttpResponse response, InterceptorChain chain);

    class InterceptorException extends RuntimeException {
        InterceptorException(Throwable throwable) {
            super(throwable);
        }
    }
}


