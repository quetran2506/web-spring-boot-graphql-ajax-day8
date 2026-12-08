package vn.edu.hcmute.day8graphql.web;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.web.bind.annotation.ControllerAdvice;

@ControllerAdvice
public class GraphqlExceptionHandler {
    @GraphQlExceptionHandler
    public GraphQLError handleNotFound(EntityNotFoundException exception, DataFetchingEnvironment environment) {
        return GraphqlErrorBuilder.newError(environment).message(exception.getMessage()).errorType(ErrorType.NOT_FOUND).build();
    }

    @GraphQlExceptionHandler
    public GraphQLError handleInvalid(IllegalArgumentException exception, DataFetchingEnvironment environment) {
        return GraphqlErrorBuilder.newError(environment).message(exception.getMessage()).errorType(ErrorType.BAD_REQUEST).build();
    }
}
