
public interface Interceptor {
    void intercept(RequestParser.HttpRequest request, HttpResponse response, InterceptorChain chain);

    class InterceptorException extends RuntimeException {
        InterceptorException(Throwable throwable) {
            super(throwable);
        }
    }
}


